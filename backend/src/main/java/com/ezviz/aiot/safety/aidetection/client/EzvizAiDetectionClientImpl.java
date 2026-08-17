package com.ezviz.aiot.safety.aidetection.client;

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

@Component
public class EzvizAiDetectionClientImpl implements EzvizAiDetectionClient {

    private static final Logger log = LoggerFactory.getLogger(EzvizAiDetectionClientImpl.class);
    private static final String BASE_PATH = "/api/service/intelligence/algo/analysis/";

    private final EzvizTokenService tokenService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public EzvizAiDetectionClientImpl(EzvizProperties properties, EzvizTokenService tokenService,
                                      ObjectMapper objectMapper, RestClient.Builder restClientBuilder) {
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(properties.resolvedApiBaseUrl()).build();
    }

    @Override
    public JsonNode detect(String algorithmName, String image, String deviceSerial) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("image", image);
        if (deviceSerial != null && !deviceSerial.isBlank()) {
            form.add("deviceSerial", deviceSerial);
        }
        return postForm(BASE_PATH + algorithmName, form, algorithmName);
    }

    private JsonNode postForm(String path, MultiValueMap<String, String> form, String operation) {
        try {
            String body = restClient.post()
                    .uri(path)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);
            return parseResponse(body, operation);
        } catch (Exception e) {
            log.error("EZVIZ {} API call failed: {}", operation, e.getMessage());
            throw new EzvizApiException("EZVIZ " + operation + " API call failed", e);
        }
    }

    private JsonNode parseResponse(String body, String operation) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String code = root.path("code").asText();
            if (!"200".equals(code)) {
                String msg = root.path("msg").asText(root.path("message").asText("unknown error"));
                log.warn("EZVIZ {} returned code={} msg={}", operation, code, msg);
                throw new EzvizApiException("EZVIZ " + operation + " failed: " + msg, code);
            }
            JsonNode data = root.path("data");
            if (data.isMissingNode()) {
                return root;
            }
            return data;
        } catch (JsonProcessingException e) {
            throw new EzvizApiException("Failed to parse EZVIZ " + operation + " response", e);
        }
    }
}
