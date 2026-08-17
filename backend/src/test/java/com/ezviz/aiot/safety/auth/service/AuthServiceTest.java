package com.ezviz.aiot.safety.auth.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.auth.dto.LoginRequest;
import com.ezviz.aiot.safety.auth.entity.SysUserEntity;
import com.ezviz.aiot.safety.auth.repository.SysUserRepository;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.security.AuthenticatedUser;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.security.JwtTokenService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private final SysUserRepository userRepository = mock(SysUserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final JwtTokenService tokenService = mock(JwtTokenService.class);
    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final AuditTrailService auditTrailService = mock(AuditTrailService.class);
    private final AuthService authService = new AuthService(userRepository, passwordEncoder, tokenService, currentUser, auditTrailService);

    @Test
    void loginReturnsTokenAndWritesSuccessAudit() {
        SysUserEntity user = user(1L, "admin", "ENABLED");
        when(userRepository.findByUsernameAndDeletedAtIsNull("admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("admin123", "{noop}admin123")).thenReturn(true);
        when(userRepository.findRoleCodes(1L)).thenReturn(List.of("ADMIN"));
        when(userRepository.findPermissionCodes(1L)).thenReturn(List.of("device:manage", "workflow:manage"));
        when(tokenService.createToken(any(AuthenticatedUser.class))).thenReturn("jwt-token");
        when(userRepository.save(any(SysUserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = authService.login(new LoginRequest("admin", "admin123"));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.user().name()).isEqualTo("系统管理员");
        assertThat(response.user().role()).isEqualTo("ADMIN");
        verify(userRepository).save(user);
        verify(auditTrailService).record(null, 1L, "AUTH_LOGIN", "LOGIN", "登录成功", "{\"username\":\"admin\"}", "SUCCESS");
        assertThat(lastLoginAt(user)).isNotNull();
    }

    @Test
    void loginRejectsWrongPasswordAndWritesFailedAudit() {
        SysUserEntity user = user(1L, "admin", "ENABLED");
        when(userRepository.findByUsernameAndDeletedAtIsNull("admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "{noop}admin123")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("admin", "wrong")))
                .isInstanceOf(BusinessException.class)
                .satisfies(error -> {
                    BusinessException exception = (BusinessException) error;
                    assertThat(exception.getCode()).isEqualTo("INVALID_CREDENTIALS");
                    assertThat(exception.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
                });

        verify(auditTrailService).record(null, 1L, "AUTH_LOGIN", "LOGIN", "登录失败", "{\"username\":\"admin\"}", "FAILED");
    }

    @Test
    void loginRejectsDisabledUserWithForbidden() {
        SysUserEntity user = user(1L, "admin", "DISABLED");
        when(userRepository.findByUsernameAndDeletedAtIsNull("admin")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new LoginRequest("admin", "admin123")))
                .isInstanceOf(BusinessException.class)
                .satisfies(error -> {
                    BusinessException exception = (BusinessException) error;
                    assertThat(exception.getCode()).isEqualTo("ACCOUNT_DISABLED");
                    assertThat(exception.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                });

        verify(auditTrailService).record(null, 1L, "AUTH_LOGIN", "LOGIN", "登录失败：账号已禁用", "{\"username\":\"admin\"}", "FAILED");
    }

    @Test
    void meReturnsCurrentAuthenticatedUser() {
        AuthenticatedUser user = new AuthenticatedUser(1L, "admin", "系统管理员", "ADMIN", "ADMIN", 1L, List.of("device:manage"));
        when(currentUser.get()).thenReturn(Optional.of(user));

        var response = authService.me();

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("系统管理员");
        assertThat(response.permissions()).containsExactly("device:manage");
    }

    @Test
    void meRejectsWhenUserIsMissing() {
        when(currentUser.get()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.me())
                .isInstanceOf(BusinessException.class)
                .satisfies(error -> {
                    BusinessException exception = (BusinessException) error;
                    assertThat(exception.getCode()).isEqualTo("UNAUTHORIZED");
                    assertThat(exception.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
                });
    }

    private SysUserEntity user(Long id, String username, String status) {
        SysUserEntity entity = new SysUserEntity();
        setId(entity, id);
        entity.setUsername(username);
        entity.setPasswordHash("{noop}admin123");
        entity.setDisplayName("系统管理员");
        entity.setUserType("ADMIN");
        entity.setStatus(status);
        return entity;
    }

    private void setId(SysUserEntity entity, Long id) {
        try {
            var field = SysUserEntity.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private Object lastLoginAt(SysUserEntity entity) {
        try {
            var field = SysUserEntity.class.getDeclaredField("lastLoginAt");
            field.setAccessible(true);
            return field.get(entity);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
