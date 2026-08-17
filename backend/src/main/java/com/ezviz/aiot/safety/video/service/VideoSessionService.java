package com.ezviz.aiot.safety.video.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.video.dto.AccessCodeSessionRequest;
import com.ezviz.aiot.safety.video.dto.AccessCodeSessionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VideoSessionService {

    private static final Duration TTL = Duration.ofMinutes(30);

    private final CurrentUser currentUser;
    private final AuditTrailService auditTrailService;
    private final Map<String, CachedAccessCode> sessions = new ConcurrentHashMap<>();
    private final Map<Long, CachedAccessCode> sessionsByPoint = new ConcurrentHashMap<>();

    public VideoSessionService(CurrentUser currentUser, AuditTrailService auditTrailService) {
        this.currentUser = currentUser;
        this.auditTrailService = auditTrailService;
    }

    public AccessCodeSessionResponse save(Long projectId, AccessCodeSessionRequest request) {
        String sessionKey = key(request.pointId(), requiredUserId());
        LocalDateTime expiresAt = LocalDateTime.now().plus(TTL);
        CachedAccessCode entry = new CachedAccessCode(request.accessCode().trim(), expiresAt);
        sessions.put(sessionKey, entry);
        sessionsByPoint.put(request.pointId(), entry);
        auditTrailService.record(
                projectId,
                currentUser.userIdOrNull(),
                "VIDEO_ACCESS_CODE",
                "SUBMIT",
                "Submitted device access code for point " + request.pointId(),
                "{\"pointId\":" + request.pointId() + "}",
                "SUCCESS"
        );
        return new AccessCodeSessionResponse(request.pointId(), "VALID", expiresAt);
    }

    public void clear(Long projectId, Long pointId) {
        sessions.remove(key(pointId, requiredUserId()));
        auditTrailService.record(
                projectId,
                currentUser.userIdOrNull(),
                "VIDEO_ACCESS_CODE",
                "CLEAR",
                "Cleared device access code for point " + pointId,
                "{\"pointId\":" + pointId + "}",
                "SUCCESS"
        );
    }

    public String getValidCodeOrNull(Long pointId) {
        CachedAccessCode cached = sessions.get(key(pointId, requiredUserId()));
        if (cached == null) {
            return null;
        }
        if (cached.expiresAt().isBefore(LocalDateTime.now())) {
            sessions.remove(key(pointId, requiredUserId()));
            return null;
        }
        return cached.accessCode();
    }

    public String getValidCodeByPointId(Long pointId) {
        CachedAccessCode cached = sessionsByPoint.get(pointId);
        if (cached == null || cached.expiresAt().isBefore(LocalDateTime.now())) {
            sessionsByPoint.remove(pointId);
            return null;
        }
        return cached.accessCode();
    }

    public String getStatus(Long pointId) {
        CachedAccessCode cached = sessions.get(key(pointId, requiredUserId()));
        if (cached == null) {
            return "MISSING";
        }
        if (cached.expiresAt().isBefore(LocalDateTime.now())) {
            sessions.remove(key(pointId, requiredUserId()));
            return "EXPIRED";
        }
        return "VALID";
    }

    private String key(Long pointId, Long userId) {
        return userId + ":" + pointId;
    }

    private Long requiredUserId() {
        Long userId = currentUser.userIdOrNull();
        if (userId == null) {
            throw new BusinessException("AUTH_REQUIRED", "Login required", HttpStatus.UNAUTHORIZED);
        }
        return userId;
    }

    private record CachedAccessCode(String accessCode, LocalDateTime expiresAt) {
    }
}
