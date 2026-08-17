package com.ezviz.aiot.safety.video.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.security.CurrentUser;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VideoSessionServiceTest {

    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final AuditTrailService auditTrailService = mock(AuditTrailService.class);
    private final VideoSessionService service = new VideoSessionService(currentUser, auditTrailService);

    @Test
    void saveMakesAccessCodeAvailableForCurrentUserSession() {
        when(currentUser.userIdOrNull()).thenReturn(7L);

        var response = service.save(1L, new com.ezviz.aiot.safety.video.dto.AccessCodeSessionRequest(10L, "123456"));

        assertThat(response.accessCodeStatus()).isEqualTo("VALID");
        assertThat(service.getValidCodeOrNull(10L)).isEqualTo("123456");
        assertThat(service.getStatus(10L)).isEqualTo("VALID");
    }
}
