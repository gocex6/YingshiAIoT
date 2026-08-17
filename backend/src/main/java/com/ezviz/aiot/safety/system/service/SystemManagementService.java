package com.ezviz.aiot.safety.system.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.auth.entity.SysUserEntity;
import com.ezviz.aiot.safety.auth.repository.SysUserRepository;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.system.dto.PermissionResponse;
import com.ezviz.aiot.safety.system.dto.RolePermissionUpdateRequest;
import com.ezviz.aiot.safety.system.dto.RoleResponse;
import com.ezviz.aiot.safety.system.dto.SystemUserRequest;
import com.ezviz.aiot.safety.system.dto.SystemUserResponse;
import com.ezviz.aiot.safety.system.entity.SysPermissionEntity;
import com.ezviz.aiot.safety.system.entity.SysRoleEntity;
import com.ezviz.aiot.safety.system.entity.SysRolePermissionEntity;
import com.ezviz.aiot.safety.system.entity.SysUserRoleEntity;
import com.ezviz.aiot.safety.system.repository.SysPermissionRepository;
import com.ezviz.aiot.safety.system.repository.SysRolePermissionRepository;
import com.ezviz.aiot.safety.system.repository.SysRoleRepository;
import com.ezviz.aiot.safety.system.repository.SysUserRoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SystemManagementService {
    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final SysPermissionRepository permissionRepository;
    private final SysUserRoleRepository userRoleRepository;
    private final SysRolePermissionRepository rolePermissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditTrailService auditTrailService;
    private final CurrentUser currentUser;

    public SystemManagementService(SysUserRepository userRepository,
                                   SysRoleRepository roleRepository,
                                   SysPermissionRepository permissionRepository,
                                   SysUserRoleRepository userRoleRepository,
                                   SysRolePermissionRepository rolePermissionRepository,
                                   PasswordEncoder passwordEncoder,
                                   AuditTrailService auditTrailService,
                                   CurrentUser currentUser) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRoleRepository = userRoleRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditTrailService = auditTrailService;
        this.currentUser = currentUser;
    }

    public List<SystemUserResponse> listUsers() {
        return userRepository.findByDeletedAtIsNullOrderByIdAsc().stream().map(this::toUserResponse).toList();
    }

    @Transactional
    public SystemUserResponse createUser(SystemUserRequest request) {
        userRepository.findByUsernameAndDeletedAtIsNull(request.username().trim()).ifPresent(item -> {
            throw new BusinessException("USERNAME_EXISTS", "Username already exists", HttpStatus.BAD_REQUEST);
        });
        SysUserEntity entity = new SysUserEntity();
        apply(entity, request, true);
        SysUserEntity saved = userRepository.save(entity);
        replaceRoles(saved.getId(), request.roleCodes());
        auditTrailService.record(1L, currentUser.userIdOrNull(), "SYSTEM_USER", "CREATE", "Create user " + saved.getUsername(), saved.getUsername(), "SUCCESS");
        return toUserResponse(saved);
    }

    @Transactional
    public SystemUserResponse updateUser(Long id, SystemUserRequest request) {
        SysUserEntity entity = getUser(id);
        apply(entity, request, false);
        userRepository.save(entity);
        replaceRoles(entity.getId(), request.roleCodes());
        auditTrailService.record(1L, currentUser.userIdOrNull(), "SYSTEM_USER", "UPDATE", "Update user " + entity.getUsername(), entity.getUsername(), "SUCCESS");
        return toUserResponse(entity);
    }

    @Transactional
    public void updateUserStatus(Long id, String status) {
        SysUserEntity entity = getUser(id);
        entity.setStatus(status);
        userRepository.save(entity);
        auditTrailService.record(1L, currentUser.userIdOrNull(), "SYSTEM_USER", "UPDATE_STATUS", "Update user status " + entity.getUsername(), status, "SUCCESS");
    }

    public List<RoleResponse> listRoles() {
        return roleRepository.findByDeletedAtIsNullOrderByIdAsc().stream()
                .map(role -> new RoleResponse(role.getId(), role.getRoleCode(), role.getRoleName(), role.getDescription(), findPermissionCodes(role.getId())))
                .toList();
    }

    public List<PermissionResponse> listPermissions() {
        return permissionRepository.findByDeletedAtIsNullOrderByPermissionCodeAsc().stream()
                .map(item -> new PermissionResponse(item.getId(), item.getPermissionCode(), item.getPermissionName(), item.getResourceType()))
                .toList();
    }

    @Transactional
    public RoleResponse updateRolePermissions(Long roleId, RolePermissionUpdateRequest request) {
        SysRoleEntity role = roleRepository.findByIdAndDeletedAtIsNull(roleId)
                .orElseThrow(() -> new BusinessException("ROLE_NOT_FOUND", "Role not found", HttpStatus.NOT_FOUND));
        List<SysPermissionEntity> permissions = request.permissionCodes().isEmpty()
                ? List.of()
                : permissionRepository.findByPermissionCodeInAndDeletedAtIsNull(request.permissionCodes());
        if (permissions.size() != request.permissionCodes().stream().distinct().count()) {
            throw new BusinessException("PERMISSION_NOT_FOUND", "One or more permission codes are invalid", HttpStatus.BAD_REQUEST);
        }
        rolePermissionRepository.deleteByRoleId(roleId);
        permissions.forEach(permission -> {
            SysRolePermissionEntity relation = new SysRolePermissionEntity();
            relation.setRoleId(roleId);
            relation.setPermissionId(permission.getId());
            rolePermissionRepository.save(relation);
        });
        auditTrailService.record(1L, currentUser.userIdOrNull(), "SYSTEM_ROLE", "UPDATE_PERMISSIONS", "Update role permissions " + role.getRoleCode(), String.join(",", request.permissionCodes()), "SUCCESS");
        return new RoleResponse(role.getId(), role.getRoleCode(), role.getRoleName(), role.getDescription(), findPermissionCodes(roleId));
    }

    private SysUserEntity getUser(Long id) {
        return userRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", HttpStatus.NOT_FOUND));
    }

    private void apply(SysUserEntity entity, SystemUserRequest request, boolean create) {
        entity.setUsername(request.username().trim());
        entity.setDisplayName(request.displayName());
        entity.setPhone(request.phone());
        entity.setEmail(request.email());
        entity.setUserType(request.userType());
        entity.setStatus(request.status());
        if (create) {
            entity.setPasswordHash(passwordEncoder.encode(request.password() == null || request.password().isBlank() ? "admin123" : request.password()));
        }
    }

    private void replaceRoles(Long userId, List<String> roleCodes) {
        List<String> safeRoleCodes = roleCodes == null ? List.of() : roleCodes.stream().distinct().toList();
        List<SysRoleEntity> roles = safeRoleCodes.isEmpty() ? List.of() : roleRepository.findByRoleCodeInAndDeletedAtIsNull(safeRoleCodes);
        if (roles.size() != safeRoleCodes.size()) {
            throw new BusinessException("ROLE_NOT_FOUND", "One or more role codes are invalid", HttpStatus.BAD_REQUEST);
        }
        userRoleRepository.deleteByUserId(userId);
        roles.forEach(role -> {
            SysUserRoleEntity relation = new SysUserRoleEntity();
            relation.setUserId(userId);
            relation.setRoleId(role.getId());
            userRoleRepository.save(relation);
        });
    }

    private List<String> findPermissionCodes(Long roleId) {
        return permissionRepository.findPermissionCodesByRoleId(roleId);
    }

    private SystemUserResponse toUserResponse(SysUserEntity user) {
        return new SystemUserResponse(user.getId(), user.getUsername(), user.getDisplayName(), user.getPhone(), user.getEmail(), user.getUserType(), user.getStatus(), userRepository.findRoleCodes(user.getId()));
    }
}
