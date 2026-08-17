package com.ezviz.aiot.safety.alarm.client;

import com.ezviz.aiot.safety.config.EzvizProperties;
import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.ezviz.service.EzvizTokenService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;

@Component
public class EzvizAlarmClient {

    private static final Logger log = LoggerFactory.getLogger(EzvizAlarmClient.class);

    private final EzvizProperties properties;
    private final EzvizTokenService tokenService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public EzvizAlarmClient(EzvizProperties properties, EzvizTokenService tokenService, ObjectMapper objectMapper, RestClient.Builder restClientBuilder) {
        this.properties = properties;
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(properties.resolvedApiBaseUrl()).build();
    }

    public List<JsonNode> listAlarms(int pageStart, int pageSize, String startTime, String endTime) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("pageStart", String.valueOf(pageStart));
            form.add("pageSize", String.valueOf(pageSize));
            if (startTime != null && !startTime.isBlank()) {
                form.add("startTime", startTime);
            }
            if (endTime != null && !endTime.isBlank()) {
                form.add("endTime", endTime);
            }
            String body = postForm(properties.resolvedAlarmListPath(), form, "alarm list");
            return parseAlarmList(body);
        });
    }

    public List<JsonNode> listAlarmsByDevice(String deviceSerial, int pageStart, int pageSize, String startTime, String endTime) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("pageStart", String.valueOf(pageStart));
            form.add("pageSize", String.valueOf(pageSize));
            if (startTime != null && !startTime.isBlank()) {
                form.add("startTime", startTime);
            }
            if (endTime != null && !endTime.isBlank()) {
                form.add("endTime", endTime);
            }
            String body = postForm("/api/lapp/alarm/device/list", form, "alarm list by device");
            return parseAlarmList(body);
        });
    }

    private List<JsonNode> parseAlarmList(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String code = root.path("code").asText();
            if (!"200".equals(code)) {
                String message = root.path("msg").asText("Ezviz API returned an error");
                log.warn("Ezviz alarm list API returned non-success code={}, message={}", code, message);
                throw new EzvizApiException("Ezviz API returned an error: " + message, code);
            }
            JsonNode data = root.path("data");
            if (data.has("alarms")) data = data.path("alarms");
            else if (data.has("list")) data = data.path("list");
            else if (data.has("items")) data = data.path("items");
            if (!data.isArray()) return List.of();
            List<JsonNode> alarms = new ArrayList<>();
            data.forEach(alarms::add);
            return alarms;
        } catch (JsonProcessingException exception) {
            log.error("Failed to parse Ezviz alarm list response");
            throw new EzvizApiException("Failed to parse Ezviz API response", exception);
        }
    }

    // ==================== Infra ====================

    private String postForm(String path, MultiValueMap<String, String> form, String operation) {
        try {
            return restClient.post()
                    .uri(path)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException exception) {
            log.error("Failed to call Ezviz {} API", operation, exception);
            throw new EzvizApiException("Ezviz " + operation + " API call failed", exception);
        }
    }

    private <T> T withTokenRetry(TokenOperation<T> operation) {
        String token = tokenService.getAccessToken();
        try {
            return operation.execute(token);
        } catch (EzvizApiException exception) {
            if (!exception.isTokenInvalid()) throw exception;
            log.warn("EZVIZ access token may be invalid, refreshing and retrying once");
            return operation.execute(tokenService.forceRefreshAccessToken());
        }
    }

    @FunctionalInterface
    private interface TokenOperation<T> {
        T execute(String token);
    }
}
