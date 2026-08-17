package com.ezviz.aiot.safety.system.controller;

import com.ezviz.aiot.safety.common.dto.StatusUpdateRequest;
import com.ezviz.aiot.safety.system.dto.PermissionResponse;
import com.ezviz.aiot.safety.system.dto.RolePermissionUpdateRequest;
import com.ezviz.aiot.safety.system.dto.RoleResponse;
import com.ezviz.aiot.safety.system.dto.SystemUserRequest;
import com.ezviz.aiot.safety.system.dto.SystemUserResponse;
import com.ezviz.aiot.safety.system.service.SystemManagementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/system")
public class SystemManagementController {
    private final SystemManagementService service;

    public SystemManagementController(SystemManagementService service) {
        this.service = service;
    }

    @GetMapping("/users")
    public List<SystemUserResponse> listUsers() { return service.listUsers(); }
    @PostMapping("/users")
    public SystemUserResponse createUser(@Valid @RequestBody SystemUserRequest request) { return service.createUser(request); }
    @PutMapping("/users/{id}")
    public SystemUserResponse updateUser(@PathVariable Long id, @Valid @RequestBody SystemUserRequest request) { return service.updateUser(id, request); }
    @PatchMapping("/users/{id}/status")
    public void updateUserStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) { service.updateUserStatus(id, request.status()); }

    @GetMapping("/roles")
    public List<RoleResponse> listRoles() { return service.listRoles(); }
    @GetMapping("/permissions")
    public List<PermissionResponse> listPermissions() { return service.listPermissions(); }
    @PutMapping("/roles/{id}/permissions")
    public RoleResponse updateRolePermissions(@PathVariable Long id, @Valid @RequestBody RolePermissionUpdateRequest request) { return service.updateRolePermissions(id, request); }
}
