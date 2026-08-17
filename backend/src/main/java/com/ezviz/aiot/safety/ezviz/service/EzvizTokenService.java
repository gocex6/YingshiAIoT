package com.ezviz.aiot.safety.ezviz.service;

import com.ezviz.aiot.safety.config.EzvizProperties;
import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.ezviz.dto.EzvizTokenStatusResponse;
import com.ezviz.aiot.safety.ezviz.entity.EzvizTokenCacheEntity;
import com.ezviz.aiot.safety.ezviz.repository.EzvizTokenCacheRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class EzvizTokenService {

    private static final Logger log = LoggerFactory.getLogger(EzvizTokenService.class);
    private static final String ACCESS_TOKEN = "ACCESS_TOKEN";
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private final EzvizProperties properties;
    private final EzvizTokenCacheRepository tokenRepository;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public EzvizTokenService(
            EzvizProperties properties,
            EzvizTokenCacheRepository tokenRepository,
            ObjectMapper objectMapper,
            RestClient.Builder restClientBuilder
    ) {
        this.properties = properties;
        this.tokenRepository = tokenRepository;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(properties.resolvedApiBaseUrl()).build();
    }

    @Transactional
    public String getAccessToken() {
        LocalDateTime now = LocalDateTime.now(ZONE);
        var cached = tokenRepository.findByTokenTypeAndDeletedAtIsNull(ACCESS_TOKEN);
        if (cached.isPresent() && "ACTIVE".equals(cached.get().getStatus()) && cached.get().getExpireTime().isAfter(now.plusMinutes(10))) {
            return cached.get().getAccessToken();
        }
        if (properties.hasAppCredentials()) {
            return refreshToken().accessToken();
        }
        if (properties.isAccessTokenFallbackEnabled() && properties.hasAccessToken()) {
            return properties.accessToken();
        }
        throw new EzvizApiException("EZVIZ_APP_KEY and EZVIZ_APP_SECRET are not configured");
    }

    @Transactional
    public String forceRefreshAccessToken() {
        if (properties.hasAppCredentials()) {
            return refreshToken().accessToken();
        }
        if (properties.isAccessTokenFallbackEnabled() && properties.hasAccessToken()) {
            return properties.accessToken();
        }
        throw new EzvizApiException("EZVIZ_APP_KEY and EZVIZ_APP_SECRET are not configured");
    }

    @Transactional
    public EzvizTokenStatusResponse refreshStatus() {
        TokenPayload payload = refreshToken();
        return new EzvizTokenStatusResponse("ACTIVE", payload.expireTime(), LocalDateTime.now(ZONE), "Token refreshed");
    }

    private TokenPayload refreshToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("appKey", properties.appKey());
        form.add("appSecret", properties.appSecret());
        try {
            String body = restClient.post()
                    .uri("/api/lapp/token/get")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);
            TokenPayload payload = parseToken(body);
            EzvizTokenCacheEntity cache = tokenRepository.findByTokenTypeAndDeletedAtIsNull(ACCESS_TOKEN)
                    .orElseGet(EzvizTokenCacheEntity::new);
            cache.setTokenType(ACCESS_TOKEN);
            cache.setAccessToken(payload.accessToken());
            cache.setExpireTime(payload.expireTime());
            cache.setRefreshedAt(LocalDateTime.now(ZONE));
            cache.setStatus("ACTIVE");
            tokenRepository.save(cache);
            log.info("EZVIZ access token refreshed, expireTime={}", payload.expireTime());
            return payload;
        } catch (RestClientException exception) {
            log.error("Failed to refresh EZVIZ access token");
            throw new EzvizApiException("EZVIZ token API call failed", exception);
        }
    }

    private TokenPayload parseToken(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String code = root.path("code").asText();
            if (!"200".equals(code)) {
                String message = root.path("msg").asText("EZVIZ token API returned an error");
                log.warn("EZVIZ token API returned non-success code={}, message={}", code, message);
                throw new EzvizApiException("EZVIZ token API returned an error: " + message, code);
            }
            JsonNode data = root.path("data");
            String token = data.path("accessToken").asText(null);
            if (token == null || token.isBlank()) {
                throw new EzvizApiException("EZVIZ token API returned empty accessToken");
            }
            long expireTime = data.path("expireTime").asLong(0L);
            LocalDateTime expireAt = expireTime > 9_999_999_999L
                    ? LocalDateTime.ofInstant(Instant.ofEpochMilli(expireTime), ZONE)
                    : LocalDateTime.now(ZONE).plusSeconds(expireTime <= 0 ? 604800 : expireTime);
            return new TokenPayload(token, expireAt);
        } catch (JsonProcessingException exception) {
            log.error("Failed to parse EZVIZ token response");
            throw new EzvizApiException("Failed to parse EZVIZ token response", exception);
        }
    }

    private record TokenPayload(String accessToken, LocalDateTime expireTime) {
    }
}
