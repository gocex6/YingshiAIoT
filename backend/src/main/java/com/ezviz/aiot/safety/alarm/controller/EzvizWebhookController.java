package com.ezviz.aiot.safety.alarm.controller;

import com.ezviz.aiot.safety.alarm.dto.AlarmWebhookResponse;
import com.ezviz.aiot.safety.alarm.service.AlarmIngestService;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.config.EzvizProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/ezviz/webhook")
public class EzvizWebhookController {

    private final EzvizProperties properties;
    private final AlarmIngestService alarmIngestService;
    private final ObjectMapper objectMapper;

    public EzvizWebhookController(EzvizProperties properties, AlarmIngestService alarmIngestService, ObjectMapper objectMapper) {
        this.properties = properties;
        this.alarmIngestService = alarmIngestService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/alarm")
    public AlarmWebhookResponse receiveAlarm(
            @RequestHeader(value = "Content-Signature", required = false) String contentSignature,
            @RequestHeader(value = "X-EZVIZ-WEBHOOK-SECRET", required = false) String legacySecret,
            @RequestParam(required = false, defaultValue = "1") Long projectId,
            @RequestBody String rawBody
    ) {
        if (!properties.hasWebhookSecret()) {
            throw new BusinessException("EZVIZ_WEBHOOK_SECRET_MISSING", "EZVIZ_WEBHOOK_SECRET is not configured", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        String providedValue = contentSignature != null ? contentSignature : legacySecret;
        if (providedValue == null || providedValue.isBlank()) {
            throw new BusinessException("WEBHOOK_SIGNATURE_MISSING", "Webhook signature header is required (Content-Signature or X-EZVIZ-WEBHOOK-SECRET)", HttpStatus.UNAUTHORIZED);
        }

        if (!isValidSignature(providedValue.trim(), rawBody)) {
            throw new BusinessException("WEBHOOK_SIGNATURE_INVALID", "Webhook signature verification failed", HttpStatus.FORBIDDEN);
        }

        try {
            JsonNode payload = objectMapper.readTree(rawBody);
            return alarmIngestService.ingest(payload, "WEBHOOK", projectId);
        } catch (Exception e) {
            throw new BusinessException("WEBHOOK_PAYLOAD_INVALID", "Failed to parse webhook payload", HttpStatus.BAD_REQUEST);
        }
    }

    private boolean isValidSignature(String providedValue, String rawBody) {
        String secret = properties.webhookSecret();

        // HMAC-SHA1 hex signatures are 40 characters long (160 bits).
        // Short values are treated as legacy plain-text secrets for backward compatibility
        // with local dev environments that use a simple shared secret header.
        if (providedValue.length() < 40) {
            return secret.equals(providedValue);
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
            byte[] signatureBytes = mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));
            String expected = bytesToHex(signatureBytes);
            return constantTimeEquals(expected, providedValue);
        } catch (Exception e) {
            return false;
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
