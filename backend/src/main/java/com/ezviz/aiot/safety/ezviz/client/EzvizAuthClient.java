package com.ezviz.aiot.safety.ezviz.client;

import com.ezviz.aiot.safety.config.EzvizProperties;
import com.ezviz.aiot.safety.ezviz.dto.EzvizAuthResponse;
import com.ezviz.aiot.safety.ezviz.service.EzvizTokenService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class EzvizAuthClient {

    private static final Logger log = LoggerFactory.getLogger(EzvizAuthClient.class);
    private static final int OFFLINE_CONFIRM_TIMEOUT_SECONDS = 120;
    private static final int ONLINE_AUTH_TIMEOUT_SECONDS = 180;
    private static final int POLL_INTERVAL_MS = 2000;

    private final EzvizProperties properties;
    private final EzvizTokenService tokenService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public EzvizAuthClient(EzvizProperties properties, EzvizTokenService tokenService, ObjectMapper objectMapper, RestClient.Builder restClientBuilder) {
        this.properties = properties;
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(properties.resolvedApiBaseUrl()).build();
    }

    public EzvizAuthResponse autoAuthorize(String deviceSerial) {
        String accessToken = tokenService.getAccessToken();
        String body = restClient.get()
                .uri("/api/userdevice/v3/devices/op/permission?accessToken={token}&deviceSerial={serial}", accessToken, deviceSerial)
                .retrieve()
                .body(String.class);
        log.info("Ezviz auto-authorize response: deviceSerial={}, body={}", deviceSerial, body);
        return parseAuthResponse(body);
    }

    public EzvizAuthResponse offlineConfirm(String deviceSerial) {
        String accessToken = tokenService.getAccessToken();
        long deadline = System.currentTimeMillis() + OFFLINE_CONFIRM_TIMEOUT_SECONDS * 1000L;
        int consecutiveTimeout = 0;

        while (System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(POLL_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return EzvizAuthResponse.failed("INTERRUPTED", "Offline confirm interrupted");
            }

            String body = restClient.get()
                    .uri("/api/userdevice/v3/devices/realtimestatus?accessToken={token}&deviceSerial={serial}", accessToken, deviceSerial)
                    .retrieve()
                    .body(String.class);

            EzvizAuthResponse response = parseAuthResponse(body);
            if (response.success()) {
                return response;
            }
            if ("2009".equals(response.code())) {
                consecutiveTimeout++;
                if (consecutiveTimeout >= 2) {
                    return EzvizAuthResponse.failed("DEVICE_OFFLINE", "Device is offline after confirm timeout");
                }
            } else {
                consecutiveTimeout = 0;
            }
        }
        return EzvizAuthResponse.failed("TIMEOUT", "Offline confirm timed out after " + OFFLINE_CONFIRM_TIMEOUT_SECONDS + "s");
    }

    public EzvizAuthResponse onlineAuthorize(String deviceSerial) {
        String accessToken = tokenService.getAccessToken();
        long deadline = System.currentTimeMillis() + ONLINE_AUTH_TIMEOUT_SECONDS * 1000L;

        while (System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(POLL_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return EzvizAuthResponse.failed("INTERRUPTED", "Online authorize interrupted");
            }

            String body = restClient.get()
                    .uri("/api/userdevice/v3/devices/permission?accessToken={token}&deviceSerial={serial}", accessToken, deviceSerial)
                    .retrieve()
                    .body(String.class);

            EzvizAuthResponse response = parseAuthResponse(body);
            if (response.success()) {
                return response;
            }
        }
        return EzvizAuthResponse.failed("TIMEOUT", "Online authorize timed out after " + ONLINE_AUTH_TIMEOUT_SECONDS + "s");
    }

    private EzvizAuthResponse parseAuthResponse(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode meta = root.path("meta");
            String code = meta.path("code").asText("49999");
            String message = meta.path("message").asText("未知错误");
            int status = root.path("status").asInt(0);
            boolean success = "200".equals(code);
            return new EzvizAuthResponse(status, code, message, success);
        } catch (Exception e) {
            log.error("Failed to parse Ezviz auth response: {}", body, e);
            return EzvizAuthResponse.failed("PARSE_ERROR", "Failed to parse response");
        }
    }
}
