package com.ezviz.aiot.safety.live.client;

import com.ezviz.aiot.safety.config.EzvizProperties;
import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.ezviz.service.EzvizTokenService;
import com.ezviz.aiot.safety.live.dto.LiveStreamResponse;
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

import java.util.ArrayList;
import java.util.List;

@Component
public class EzvizLiveClient {

    private static final Logger log = LoggerFactory.getLogger(EzvizLiveClient.class);
    private static final String STREAM_BASE = "/api/service/media/streammanage";

    private final EzvizTokenService tokenService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public EzvizLiveClient(EzvizProperties properties, EzvizTokenService tokenService, ObjectMapper objectMapper, RestClient.Builder restClientBuilder) {
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(properties.resolvedApiBaseUrl()).build();
    }

    // ==================== Live Stream Management ====================

    public String createStream(String deviceSerial, int channelNo, String startTime, String endTime, int accessType) {
        String token = tokenService.getAccessToken();
        String body = restClient.post()
                .uri(STREAM_BASE + "/stream?accessType={accessType}&startTime={start}&endTime={end}",
                        accessType, startTime, endTime)
                .header("accessToken", token)
                .header("deviceSerial", deviceSerial)
                .header("localIndex", String.valueOf(channelNo))
                .contentType(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
        JsonNode data = parseMetaBody(body, "create stream");
        return data.path("streamId").asText();
    }

    public void updateStream(String streamId, String startTime, String endTime) {
        String token = tokenService.getAccessToken();
        restClient.put()
                .uri(STREAM_BASE + "/stream?streamId={id}&startTime={start}&endTime={end}",
                        streamId, startTime, endTime)
                .header("accessToken", token)
                .retrieve()
                .body(String.class);
    }

    public void deleteStream(String streamId) {
        String token = tokenService.getAccessToken();
        restClient.delete()
                .uri(STREAM_BASE + "/stream?streamId={id}", streamId)
                .header("accessToken", token)
                .retrieve()
                .body(String.class);
    }

    public void changeStreamStatus(String streamId, int status) {
        String token = tokenService.getAccessToken();
        restClient.put()
                .uri(STREAM_BASE + "/stream/status?streamId={id}&status={status}", streamId, status)
                .header("accessToken", token)
                .retrieve()
                .body(String.class);
    }

    public String getStreamAddress(String streamId, int protocol, int quality) {
        String token = tokenService.getAccessToken();
        String body = restClient.get()
                .uri(STREAM_BASE + "/stream/address?streamId={id}&protocol={p}&quality={q}",
                        streamId, protocol, quality)
                .header("accessToken", token)
                .retrieve()
                .body(String.class);
        return parseMetaBody(body, "stream address").path("address").asText();
    }

    public List<LiveStreamResponse> listStreams(String deviceSerial, int pageStart, int pageSize, Integer accessType, Integer status) {
        String token = tokenService.getAccessToken();
        StringBuilder uri = new StringBuilder(STREAM_BASE + "/stream/list?pageStart=" + pageStart + "&pageSize=" + pageSize);
        if (accessType != null) uri.append("&accessType=").append(accessType);
        if (status != null) uri.append("&status=").append(status);

        var request = restClient.get().uri(uri.toString()).header("accessToken", token);
        if (deviceSerial != null && !deviceSerial.isBlank()) request.header("deviceSerial", deviceSerial);

        String body = request.retrieve().body(String.class);
        return parseStreamList(body);
    }

    // ==================== Video Recording ====================

    public JsonNode queryCloudRecords(String deviceSerial, int channelNo, String startTime, String endTime) {
        String token = tokenService.getAccessToken();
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
    }

    public JsonNode queryLocalRecords(String deviceSerial, int channelNo, String startTime, String endTime) {
        String token = tokenService.getAccessToken();
        String body = restClient.get()
                .uri("/api/v3/device/local/video/unify/query?startTime={start}&endTime={end}&recordType={type}",
                        toEpochSecond(startTime), toEpochSecond(endTime), 1)
                .header("accessToken", token)
                .header("deviceSerial", deviceSerial)
                .header("localIndex", String.valueOf(channelNo))
                .retrieve()
                .body(String.class);
        return parseMetaBody(body, "local records");
    }

    // ==================== Traffic / Bandwidth ====================

    public JsonNode getTrafficTotal() {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        String body = restClient.post()
                .uri("/api/lapp/traffic/user/total")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(String.class);
        return parseLappBody(body, "traffic total");
    }

    public JsonNode getTrafficDailyDetail(String startTime, String endTime, int pageStart, int pageSize) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("startTime", toEpochSecond(startTime));
        form.add("endTime", toEpochSecond(endTime));
        form.add("pageStart", String.valueOf(pageStart));
        form.add("pageSize", String.valueOf(pageSize));
        String body = restClient.post()
                .uri("/api/lapp/traffic/user/detail")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(String.class);
        return parseLappBody(body, "traffic daily");
    }

    public JsonNode getTrafficDayDetail(String flowTime, int pageStart, int pageSize) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("flowTime", toEpochSecond(flowTime));
        form.add("pageStart", String.valueOf(pageStart));
        form.add("pageSize", String.valueOf(pageSize));
        String body = restClient.post()
                .uri("/api/lapp/traffic/day/detail")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(String.class);
        return parseLappBody(body, "traffic day detail");
    }

    public JsonNode getTrafficDeviceDetail(String deviceSerial, String startTime, String endTime, int pageStart, int pageSize) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("deviceSerial", deviceSerial);
        form.add("startTime", toEpochSecond(startTime));
        form.add("endTime", toEpochSecond(endTime));
        form.add("pageStart", String.valueOf(pageStart));
        form.add("pageSize", String.valueOf(pageSize));
        String body = restClient.post()
                .uri("/api/lapp/traffic/device/detail")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(String.class);
        return parseLappBody(body, "traffic device");
    }

    // ==================== Push Record History ====================

    public JsonNode listPushRecords(String streamId, String startTime, String endTime, int pageStart, int pageSize) {
        String token = tokenService.getAccessToken();
        String body = restClient.get()
                .uri(STREAM_BASE + "/stream/record/list?streamId={id}&startTime={start}&endTime={end}&pageStart={ps}&pageSize={pz}",
                        streamId, startTime, endTime, pageStart, pageSize)
                .header("accessToken", token)
                .retrieve()
                .body(String.class);
        return parseMetaBody(body, "push records");
    }

    // ==================== Invalidate Playback Address ====================

    public void invalidateAddress(String deviceSerial, String urlId) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("deviceSerial", deviceSerial);
        form.add("urlId", urlId);
        restClient.post()
                .uri("/api/lapp/v2/live/address/disable")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(String.class);
    }

    // ==================== Video Encode Format ====================

    public int queryEncodeFormat(String deviceSerial, int channelNo, int streamType) {
        String token = tokenService.getAccessToken();
        String body = restClient.get()
                .uri("/api/v3/das/device/video/encode?streamType={st}", streamType)
                .header("accessToken", token)
                .header("deviceSerial", deviceSerial)
                .header("channelNo", String.valueOf(channelNo))
                .retrieve()
                .body(String.class);
        return parseMetaBody(body, "encode query").path("videoCode").asInt(-1);
    }

    public void switchEncodeFormat(String deviceSerial, int channelNo, String encodeType) {
        String token = tokenService.getAccessToken();
        restClient.put()
                .uri("/api/v3/device/video/encodeType")
                .header("accessToken", token)
                .header("deviceSerial", deviceSerial)
                .header("channelNo", String.valueOf(channelNo))
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"encodeType\":\"" + encodeType + "\"}")
                .retrieve()
                .body(String.class);
    }

    // ==================== AAC Audio Transcode ====================

    public boolean queryAacSupport(String deviceSerial, int channelNo) {
        String token = tokenService.getAccessToken();
        String body = restClient.get()
                .uri("/api/service/media/aac/transfer")
                .header("accessToken", token)
                .header("deviceSerial", deviceSerial)
                .header("localIndex", String.valueOf(channelNo))
                .retrieve()
                .body(String.class);
        return parseMetaBody(body, "aac support").path("enable").asBoolean(false);
    }

    public void setAacTranscode(String deviceSerial, int channelNo, boolean enable) {
        String token = tokenService.getAccessToken();
        restClient.post()
                .uri("/api/service/media/aac/transfer?enable={en}", enable ? 1 : 0)
                .header("accessToken", token)
                .header("deviceSerial", deviceSerial)
                .header("localIndex", String.valueOf(channelNo))
                .retrieve()
                .body(String.class);
    }

    // ==================== Concurrency ====================

    public void updateLimit(java.util.Map<String, Object> body) {
        // Delegate to ezviz concurrency update API
        String token = tokenService.getAccessToken();
        restClient.put()
                .uri("/api/v3/mall/online/user/limit/live")
                .header("accessToken", token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
    }

    public JsonNode getLiveLimit(String liveType) {
        String token = tokenService.getAccessToken();
        String body = restClient.get()
                .uri("/api/v3/mall/online/user/limit/live?liveType={type}", liveType)
                .header("accessToken", token)
                .retrieve()
                .body(String.class);
        return parseMetaBody(body, "live limit");
    }

    // ==================== Time Helpers ====================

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

    // ==================== Response Parsers ====================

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

    private List<LiveStreamResponse> parseStreamList(String body) {
        List<LiveStreamResponse> result = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode meta = root.path("meta");
            if (meta.path("code").asInt(200) != 200) return result;
            JsonNode list = root.path("data").path("streamList");
            if (!list.isArray()) return result;
            for (JsonNode item : list) {
                result.add(new LiveStreamResponse(
                        item.path("streamId").asText(),
                        item.path("access_type").asInt(),
                        item.path("status").asInt(),
                        item.path("clientNum").asInt(0),
                        item.path("bitrate").asDouble(0),
                        item.path("bandwidth").asDouble(0),
                        item.path("latestPubTime").asText()
                ));
            }
        } catch (Exception e) {
            log.error("Failed to parse stream list", e);
        }
        return result;
    }
}
