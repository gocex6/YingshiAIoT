package com.ezviz.aiot.safety.video.client;

import com.ezviz.aiot.safety.config.EzvizProperties;
import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.ezviz.service.EzvizTokenService;
import com.ezviz.aiot.safety.video.dto.EzvizVideoAddress;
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
public class EzvizMediaClient {

    private static final Logger log = LoggerFactory.getLogger(EzvizMediaClient.class);

    private final EzvizProperties properties;
    private final EzvizTokenService tokenService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;
    private final RestClient vodRestClient;

    public EzvizMediaClient(EzvizProperties properties, EzvizTokenService tokenService, ObjectMapper objectMapper, RestClient.Builder restClientBuilder) {
        this.properties = properties;
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(properties.resolvedApiBaseUrl()).build();
        this.vodRestClient = restClientBuilder.baseUrl("https://hls01open.ys7.com").build();
    }

    // ==================== Video Address ====================

    public EzvizVideoAddress getLiveAddress(String deviceSerial, int channelNo, int quality, String accessCode) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = baseVideoForm(token, deviceSerial, channelNo, quality, properties.resolvedLiveProtocol(), accessCode);
            return requestVideoAddress("/api/lapp/v2/live/address/get", form, "live");
        });
    }

    public EzvizVideoAddress getPlaybackAddress(String deviceSerial, int channelNo, String startTime, String endTime, int quality, String accessCode) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("channelNo", String.valueOf(channelNo));
            form.add("type", "3"); // 3=cloud playback, 2=local playback
            form.add("protocol", String.valueOf(properties.resolvedPlaybackProtocol()));
            form.add("startTime", startTime);
            form.add("stopTime", endTime);
            if (accessCode != null && !accessCode.isBlank()) {
                form.add("verifyCode", accessCode);
            }
            return requestVideoAddress("/api/lapp/v2/live/address/get", form, "playback");
        });
    }

    // ==================== Cloud VOD Playback ====================

    public EzvizVideoAddress getCloudVodAddress(String deviceSerial, int channelNo, String startTime, String endTime) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("startTime", startTime);
            form.add("endTime", endTime);
            form.add("format", "HLS");
            form.add("expireSeconds", "7200");
            String body = vodRestClient.post()
                    .uri("/api/service/open/vod/file/address/hls")
                    .header("accessToken", token)
                    .header("deviceSerial", deviceSerial)
                    .header("localIndex", String.valueOf(channelNo))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);
            JsonNode data = parseMetaBody(body, "cloud vod");
            if (data.isArray() && !data.isEmpty()) {
                JsonNode item = data.get(0);
                String url = item.path("hlsAddress").asText();
                if (url.isBlank()) url = item.path("url").asText();
                return new EzvizVideoAddress(url, item.path("expireTime").asText());
            }
            throw new EzvizApiException("Cloud VOD returned empty data");
        });
    }

    // ==================== Recording ====================

    public JsonNode queryLocalRecords(String deviceSerial, int channelNo, String startTime, String endTime) {
        return withTokenRetry(token -> {
            String body = restClient.get()
                    .uri("/api/v3/device/local/video/unify/query?startTime={start}&endTime={end}&recordType={type}",
                            toEpochSecond(startTime), toEpochSecond(endTime), 1)
                    .header("accessToken", token)
                    .header("deviceSerial", deviceSerial)
                    .header("localIndex", String.valueOf(channelNo))
                    .retrieve()
                    .body(String.class);
            return parseMetaBody(body, "local records");
        });
    }

    public JsonNode queryCloudRecords(String deviceSerial, int channelNo, String startTime, String endTime) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("channelNo", String.valueOf(channelNo));
            form.add("startTime", toEpochMilli(startTime));
            form.add("endTime", toEpochMilli(endTime));
            form.add("recType", "1");
            String body = restClient.post()
                    .uri("/api/lapp/video/by/time")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);
            return parseLappBody(body, "cloud records");
        });
    }

    // ==================== PTZ ====================

    private static final java.util.Map<String, String> PTZ_DIRECTION = java.util.Map.<String, String>ofEntries(
            java.util.Map.entry("UP", "0"),
            java.util.Map.entry("DOWN", "1"),
            java.util.Map.entry("LEFT", "2"),
            java.util.Map.entry("RIGHT", "3"),
            java.util.Map.entry("UP_LEFT", "4"),
            java.util.Map.entry("DOWN_LEFT", "5"),
            java.util.Map.entry("UP_RIGHT", "6"),
            java.util.Map.entry("DOWN_RIGHT", "7"),
            java.util.Map.entry("ZOOM_IN", "8"),
            java.util.Map.entry("ZOOM_OUT", "9")
    );

    public void startPtz(String deviceSerial, int channelNo, String command, int speed) {
        String direction = PTZ_DIRECTION.getOrDefault(command, command);
        withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("channelNo", String.valueOf(channelNo));
            form.add("direction", direction);
            form.add("speed", String.valueOf(speed));
            postForm("/api/lapp/device/ptz/start", form, "ptz start");
            return null;
        });
    }

    public void stopPtz(String deviceSerial, int channelNo) {
        withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("channelNo", String.valueOf(channelNo));
            postForm("/api/lapp/device/ptz/stop", form, "ptz stop");
            return null;
        });
    }

    public void gotoPreset(String deviceSerial, int channelNo, int presetIndex) {
        withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("channelNo", String.valueOf(channelNo));
            form.add("index", String.valueOf(presetIndex));
            postForm("/api/lapp/device/ptz/preset/move", form, "ptz goto preset");
            return null;
        });
    }

    public JsonNode createPreset(String deviceSerial, int channelNo, String presetName) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("channelNo", String.valueOf(channelNo));
            form.add("presetName", presetName);
            String body = postForm("/api/lapp/device/ptz/preset/add", form, "ptz create preset");
            return parseSuccessBody(body, "ptz create preset");
        });
    }

    public void deletePreset(String deviceSerial, int channelNo, int presetIndex) {
        withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("channelNo", String.valueOf(channelNo));
            form.add("index", String.valueOf(presetIndex));
            postForm("/api/lapp/device/ptz/preset/clear", form, "ptz delete preset");
            return null;
        });
    }

    // ==================== Response Parsers ====================

    private MultiValueMap<String, String> baseVideoForm(String token, String deviceSerial, int channelNo, int quality, int protocol, String accessCode) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("deviceSerial", deviceSerial);
        form.add("channelNo", String.valueOf(channelNo));
        form.add("quality", String.valueOf(quality));
        form.add("protocol", String.valueOf(protocol));
        if (accessCode != null && !accessCode.isBlank()) {
            form.add("verifyCode", accessCode);
        }
        return form;
    }

    private EzvizVideoAddress requestVideoAddress(String path, MultiValueMap<String, String> form, String operation) {
        try {
            String body = postForm(path, form, operation + " address");
            return parseVideoAddress(body, operation);
        } catch (RestClientException exception) {
            log.error("Failed to call Ezviz {} address API, deviceSerial={}, channelNo={}",
                    operation, form.getFirst("deviceSerial"), form.getFirst("channelNo"), exception);
            throw new EzvizApiException("Ezviz video address API call failed", exception);
        }
    }

    private EzvizVideoAddress parseVideoAddress(String body, String operation) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String code = root.path("code").asText();
            if (!"200".equals(code)) {
                String message = root.path("msg").asText("Ezviz API returned an error");
                log.warn("Ezviz {} address API returned non-success code={}, message={}", operation, code, message);
                throw new EzvizApiException("Ezviz API returned an error: " + message, code);
            }
            JsonNode data = root.path("data");
            if (data.isArray() && !data.isEmpty()) data = data.get(0);
            String url = firstText(data, "url", "liveAddress", "playbackAddress", "hls", "address");
            if (url == null || url.isBlank()) {
                log.warn("Ezviz {} address API returned empty url", operation);
                throw new EzvizApiException("Ezviz API returned empty playable address");
            }
            String expireTime = firstText(data, "expireTime", "expire", "expiration");
            return new EzvizVideoAddress(url, expireTime);
        } catch (JsonProcessingException exception) {
            log.error("Failed to parse Ezviz {} address response", operation);
            throw new EzvizApiException("Failed to parse Ezviz API response", exception);
        }
    }

    private JsonNode parseSuccessBody(String body, String operation) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String code = root.path("code").asText();
            if (!"200".equals(code)) {
                String message = root.path("msg").asText("Ezviz API returned an error");
                throw new EzvizApiException("Ezviz " + operation + " API returned an error: " + message, code);
            }
            return root.path("data");
        } catch (JsonProcessingException e) {
            throw new EzvizApiException("Failed to parse Ezviz " + operation + " response", e);
        }
    }

    private JsonNode parseMetaBody(String body, String operation) {
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode meta = root.path("meta");
            int code = meta.path("code").asInt(49999);
            if (code != 200) {
                String msg = meta.path("message").asText("unknown error");
                throw new EzvizApiException("Ezviz " + operation + " failed: " + msg, String.valueOf(code));
            }
            return root.path("data");
        } catch (JsonProcessingException e) {
            throw new EzvizApiException("Failed to parse Ezviz " + operation + " response", e);
        }
    }

    private JsonNode parseLappBody(String body, String operation) {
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

    private String firstText(JsonNode node, String... fields) {
        for (String field : fields) {
            String value = node.path(field).asText(null);
            if (value != null && !value.isBlank()) return value;
        }
        return null;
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

    private String toEpochSecond(String timeString) {
        if (timeString == null || timeString.isBlank()) return "0";
        if (timeString.matches("\\d{10}")) return timeString;
        try {
            java.time.LocalDateTime ldt = java.time.LocalDateTime.parse(timeString, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            return String.valueOf(ldt.atZone(java.time.ZoneId.of("Asia/Shanghai")).toEpochSecond());
        } catch (Exception e) {
            log.warn("Failed to parse time string: {}", timeString);
            return "0";
        }
    }

    private String toEpochMilli(String timeString) {
        if (timeString == null || timeString.isBlank()) return "0";
        if (timeString.matches("\\d{13}")) return timeString;
        try {
            java.time.LocalDateTime ldt = java.time.LocalDateTime.parse(timeString, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            return String.valueOf(ldt.atZone(java.time.ZoneId.of("Asia/Shanghai")).toInstant().toEpochMilli());
        } catch (Exception e) {
            log.warn("Failed to parse time string: {}", timeString);
            return "0";
        }
    }

    @FunctionalInterface
    private interface TokenOperation<T> {
        T execute(String token);
    }
}
