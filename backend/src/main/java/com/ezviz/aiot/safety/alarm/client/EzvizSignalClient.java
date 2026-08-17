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
public class EzvizSignalClient {

    private static final Logger log = LoggerFactory.getLogger(EzvizSignalClient.class);
    private static final String CONSUMER_BASE = "/api/lapp/mq/v2/consumer";

    private final EzvizTokenService tokenService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public EzvizSignalClient(EzvizProperties properties, EzvizTokenService tokenService, ObjectMapper objectMapper, RestClient.Builder restClientBuilder) {
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(properties.resolvedApiBaseUrl()).build();
    }

    public String createConsumer(String consumerName) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        String body = restClient.post()
                .uri(CONSUMER_BASE + "/{name}", consumerName)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(String.class);
        JsonNode data = parseBody(body, "create consumer " + consumerName);
        return data.path("consumerId").asText();
    }

    public JsonNode consumeMessages(String consumerName, String consumerId) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("consumerId", consumerId);
        try {
            String body = restClient.post()
                    .uri(CONSUMER_BASE + "/messages")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);
            return parseBody(body, "consume messages");
        } catch (RestClientException e) {
            log.warn("Failed to consume messages for consumer {}", consumerId, e);
            return null;
        }
    }

    public void deleteConsumer(String consumerName, String consumerId) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("consumerId", consumerId);
        try {
            String body = restClient.post()
                    .uri(CONSUMER_BASE + "/{name}/delete", consumerName)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);
            parseBody(body, "delete consumer " + consumerName);
        } catch (RestClientException e) {
            log.warn("Failed to delete consumer {}", consumerName, e);
            throw new EzvizApiException("Failed to delete consumer: " + e.getMessage(), e);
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
