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

@Component
public class EzvizAiClient {

    private static final Logger log = LoggerFactory.getLogger(EzvizAiClient.class);

    private final EzvizTokenService tokenService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public EzvizAiClient(EzvizProperties properties, EzvizTokenService tokenService, ObjectMapper objectMapper, RestClient.Builder restClientBuilder) {
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(properties.resolvedApiBaseUrl()).build();
    }

    public JsonNode detectHelmet(String image, int dataType) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("dataType", String.valueOf(dataType));
        form.add("image", image);
        form.add("serviceType", "helmet");
        try {
            String body = restClient.post()
                    .uri("/api/lapp/intelligence/target/analysis")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);
            return parseBody(body, "helmet detection");
        } catch (RestClientException e) {
            log.error("Failed to call Ezviz helmet detection API", e);
            throw new EzvizApiException("Ezviz helmet detection API call failed", e);
        }
    }

    public JsonNode detectPerson(String image, int dataType) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("dataType", String.valueOf(dataType));
        form.add("image", image);
        form.add("serviceType", "person");
        try {
            String body = restClient.post()
                    .uri("/api/lapp/intelligence/target/analysis")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);
            return parseBody(body, "person detection");
        } catch (RestClientException e) {
            log.error("Failed to call Ezviz person detection API", e);
            throw new EzvizApiException("Ezviz person detection API call failed", e);
        }
    }

    private JsonNode parseBody(String body, String operation) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String code = root.path("code").asText();
            if (!"200".equals(code)) {
                String msg = root.path("msg").asText("unknown error");
                throw new EzvizApiException("Ezviz " + operation + " failed: " + msg, code);
            }
            return root.path("data");
        } catch (JsonProcessingException e) {
            throw new EzvizApiException("Failed to parse Ezviz " + operation + " response", e);
        }
    }
}
