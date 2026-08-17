package com.ezviz.aiot.safety.auth.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.auth.dto.AuthUserResponse;
import com.ezviz.aiot.safety.auth.dto.LoginRequest;
import com.ezviz.aiot.safety.auth.dto.LoginResponse;
import com.ezviz.aiot.safety.auth.entity.SysUserEntity;
import com.ezviz.aiot.safety.auth.repository.SysUserRepository;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.security.AuthenticatedUser;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.security.JwtTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    private final SysUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokenService;
    private final CurrentUser currentUser;
    private final AuditTrailService auditTrailService;

    public AuthService(SysUserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenService tokenService,
                       CurrentUser currentUser,
                       AuditTrailService auditTrailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.currentUser = currentUser;
        this.auditTrailService = auditTrailService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String username = request.username().trim();
        SysUserEntity user = userRepository.findByUsernameAndDeletedAtIsNull(username).orElse(null);
        if (user == null) {
            recordLoginAudit(null, username, "登录失败", "FAILED");
            throw new BusinessException("INVALID_CREDENTIALS", "账号或密码错误", HttpStatus.UNAUTHORIZED);
        }
        if (!"ENABLED".equals(user.getStatus())) {
            recordLoginAudit(user.getId(), username, "登录失败：账号已禁用", "FAILED");
            throw new BusinessException("ACCOUNT_DISABLED", "账号已被禁用", HttpStatus.FORBIDDEN);
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            recordLoginAudit(user.getId(), username, "登录失败", "FAILED");
            throw new BusinessException("INVALID_CREDENTIALS", "账号或密码错误", HttpStatus.UNAUTHORIZED);
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        AuthenticatedUser principal = toPrincipal(user);
        recordLoginAudit(user.getId(), username, "登录成功", "SUCCESS");
        return new LoginResponse(tokenService.createToken(principal), toResponse(principal));
    }

    public AuthUserResponse me() {
        return currentUser.get()
                .map(this::toResponse)
                .orElseThrow(() -> new BusinessException("UNAUTHORIZED", "未登录", HttpStatus.UNAUTHORIZED));
    }

    private AuthenticatedUser toPrincipal(SysUserEntity user) {
        List<String> roleCodes = userRepository.findRoleCodes(user.getId());
        List<String> roleNames = userRepository.findRoleNames(user.getId());
        List<String> permissions = userRepository.findPermissionCodes(user.getId());
        String roleCode = roleCodes.isEmpty() ? user.getUserType() : roleCodes.get(0);
        String role = toBusinessRole(roleCode, roleNames.isEmpty() ? user.getUserType() : roleNames.get(0));
        Long projectId = 1L;
        return new AuthenticatedUser(user.getId(), user.getUsername(), user.getDisplayName(), role, roleCode, projectId, permissions);
    }

    private AuthUserResponse toResponse(AuthenticatedUser user) {
        return new AuthUserResponse(user.id(), user.displayName(), user.role(), user.roleCode(), user.projectId(), user.permissions());
    }

    private void recordLoginAudit(Long userId, String username, String description, String resultStatus) {
        String payload = "{\"username\":\"" + username.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}";
        auditTrailService.record(null, userId, "AUTH_LOGIN", "LOGIN", description, payload, resultStatus);
    }

    private String toBusinessRole(String roleCode, String fallback) {
        return roleCode != null ? roleCode : fallback;
    }
}
