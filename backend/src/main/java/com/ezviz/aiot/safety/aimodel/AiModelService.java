package com.ezviz.aiot.safety.aimodel;

import com.ezviz.aiot.safety.aimodel.dto.AiModelDetectRequest;
import com.ezviz.aiot.safety.aimodel.dto.AiModelDetectResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class AiModelService {

    private static final Logger log = LoggerFactory.getLogger(AiModelService.class);

    private final AiModelProperties properties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public AiModelService(AiModelProperties properties, RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .build();
    }

    /**
     * 检查 Python AI 服务健康状态
     */
    public boolean isHealthy() {
        try {
            String body = restClient.get()
                    .uri("/health")
                    .retrieve()
                    .body(String.class);
            JsonNode node = objectMapper.readTree(body);
            return node != null && "ok".equals(node.path("status").asText());
        } catch (Exception e) {
            log.warn("AI model service health check failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 调用 Python 服务进行检测
     */
    public AiModelDetectResponse detect(AiModelDetectRequest request) {
        double conf = request.conf() != null ? request.conf() : properties.getDefaultConfidence();
        Map<String, Object> bodyMap = Map.of(
                "image", request.image(),
                "conf", conf
        );

        try {
            String bodyJson = objectMapper.writeValueAsString(bodyMap);
            String fullUrl = properties.getBaseUrl() + "/detect";
            log.info("Sending AI detect to {}, body length {}", fullUrl, bodyJson.length());

            // 使用完整 URL 避免 baseUrl 拼接问题
            String responseJson = RestClient.create()
                    .post()
                    .uri(fullUrl)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(bodyJson)
                    .retrieve()
                    .body(String.class);

            log.info("AI detect response: {} chars", responseJson != null ? responseJson.length() : 0);
            return objectMapper.readValue(responseJson, AiModelDetectResponse.class);
        } catch (AiModelException e) {
            throw e;
        } catch (Exception e) {
            log.error("AI model detection failed: {}", e.getMessage());
            throw new AiModelException("AI 模型检测失败: " + e.getMessage(), e);
        }
    }
}
