package com.ezviz.aiot.safety.device.client;

import com.ezviz.aiot.safety.config.EzvizProperties;
import com.ezviz.aiot.safety.device.dto.EzvizAddDeviceResult;
import com.ezviz.aiot.safety.device.dto.EzvizCameraItem;
import com.ezviz.aiot.safety.device.dto.EzvizCaptureResult;
import com.ezviz.aiot.safety.device.dto.EzvizDeviceInfo;
import com.ezviz.aiot.safety.device.dto.EzvizDeviceItem;
import com.ezviz.aiot.safety.device.dto.EzvizDeviceStatus;
import com.ezviz.aiot.safety.device.dto.EzvizSupportResult;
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

import java.util.ArrayList;
import java.util.List;

@Component
public class EzvizDeviceClient {

    private static final Logger log = LoggerFactory.getLogger(EzvizDeviceClient.class);

    private final EzvizProperties properties;
    private final EzvizTokenService tokenService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public EzvizDeviceClient(EzvizProperties properties, EzvizTokenService tokenService, ObjectMapper objectMapper, RestClient.Builder restClientBuilder) {
        this.properties = properties;
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(properties.resolvedApiBaseUrl()).build();
    }

    public List<EzvizDeviceItem> listDevices(int pageStart, int pageSize) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("pageStart", String.valueOf(pageStart));
            form.add("pageSize", String.valueOf(pageSize));
            String body = postForm("/api/lapp/device/list", form, "device list");
            return parseDeviceList(body);
        });
    }

    public List<EzvizCameraItem> listCameras(String deviceSerial, int pageStart, int pageSize) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("pageStart", String.valueOf(pageStart));
            form.add("pageSize", String.valueOf(pageSize));
            String body = postForm("/api/lapp/device/camera/list", form, "camera list");
            return parseCameraList(body, deviceSerial);
        });
    }

    public EzvizDeviceInfo getDeviceInfo(String deviceSerial) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            String body = postForm("/api/lapp/device/info", form, "device info");
            return parseDeviceInfo(body);
        });
    }

    public JsonNode getDeviceCapacity(String deviceSerial) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            String body = postForm("/api/lapp/device/capacity", form, "device capacity");
            return parseSuccessBody(body, "device capacity");
        });
    }

    public EzvizDeviceStatus getDeviceStatus(String deviceSerial, int channelNo) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("channel", String.valueOf(channelNo));
            String body = postForm("/api/lapp/device/status/get", form, "device status");
            return parseDeviceStatus(body);
        });
    }

    public EzvizSupportResult checkEzvizSupport(String model, String version) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("appKey", properties.appKey());
            form.add("model", model);
            form.add("version", version);
            String body = postForm("/api/lapp/device/support/ezviz", form, "ezviz support check");
            return parseSupportResult(body);
        });
    }

    public EzvizAddDeviceResult addDevice(String deviceSerial, String validateCode) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("validateCode", validateCode);
            String body = postForm("/api/lapp/device/add", form, "device add");
            return parseDeviceAddResult(body);
        });
    }

    public void deleteDevice(String deviceSerial) {
        withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            postForm("/api/lapp/device/delete", form, "device delete");
            return null;
        });
    }

    public EzvizCaptureResult captureImage(String deviceSerial, int channelNo, int quality) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("channelNo", String.valueOf(channelNo));
            form.add("quality", String.valueOf(quality));
            String body = postForm("/api/lapp/device/capture", form, "device capture");
            return parseCaptureResult(body);
        });
    }

    public JsonNode getDeviceVersion(String deviceSerial) {
        return withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            String body = postForm("/api/lapp/device/version/info", form, "device version");
            return parseSuccessBody(body, "device version");
        });
    }

    public void enableVideoEncryption(String deviceSerial) {
        withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            postForm("/api/lapp/device/encrypt/on", form, "enable encryption");
            return null;
        });
    }

    public void disableVideoEncryption(String deviceSerial) {
        withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            postForm("/api/lapp/device/encrypt/off", form, "disable encryption");
            return null;
        });
    }

    public void updateVideoEncryptionPassword(String deviceSerial, String newPassword) {
        withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("newPassword", newPassword);
            postForm("/api/lapp/device/encrypt/password/update", form, "update encryption password");
            return null;
        });
    }

    public void renameChannel(String deviceSerial, int channelNo, String newName) {
        withTokenRetry(token -> {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("accessToken", token);
            form.add("deviceSerial", deviceSerial);
            form.add("channelNo", String.valueOf(channelNo));
            form.add("channelName", newName);
            postForm("/api/lapp/device/camera/name/update", form, "rename channel");
            return null;
        });
    }

    // ==================== Response Parsers ====================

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

    private EzvizDeviceInfo parseDeviceInfo(String body) {
        JsonNode data = parseSuccessBody(body, "device info");
        return new EzvizDeviceInfo(
                data.path("deviceSerial").asText(),
                data.path("deviceName").asText(),
                data.path("model").asText(),
                data.path("category").asText(),
                data.path("status").asInt(0),
                data.path("defence").asInt(0),
                data.path("isEncrypt").asInt(0),
                data.path("alarmSoundMode").asInt(0),
                data.path("offlineNotify").asInt(0),
                data.path("netType").asText(),
                data.path("signal").asText()
        );
    }

    private EzvizDeviceStatus parseDeviceStatus(String body) {
        JsonNode data = parseSuccessBody(body, "device status");
        return new EzvizDeviceStatus(
                data.path("privacyStatus").asInt(0),
                data.path("pirStatus").asInt(0),
                data.path("alarmSoundMode").asInt(0),
                data.path("battryStatus").asInt(-1),
                data.path("lockSignal").asInt(-1),
                data.path("diskNum").asInt(0),
                data.path("diskState").asText(),
                data.path("cloudStatus").asInt(0),
                data.path("nvrDiskNum").asInt(0),
                data.path("nvrDiskState").asText(),
                data.path("netAddress").asText(),
                data.path("signal").asInt(0),
                data.path("wakeUpStatus").asInt(0),
                data.path("cloudType").asText()
        );
    }

    private EzvizSupportResult parseSupportResult(String body) {
        JsonNode root;
        try { root = objectMapper.readTree(body); } catch (JsonProcessingException e) { return new EzvizSupportResult("", "", false); }
        if (!"200".equals(root.path("code").asText())) return new EzvizSupportResult("", "", false);
        JsonNode data = root.path("data");
        if (data.isArray() && !data.isEmpty()) data = data.get(0);
        return new EzvizSupportResult(
                data.path("model").asText(),
                data.path("version").asText(),
                data.path("isSupport").asInt(0) == 1
        );
    }

    private EzvizCaptureResult parseCaptureResult(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String code = root.path("code").asText();
            String msg = root.path("msg").asText();
            String picUrl = root.path("data").path("picUrl").asText();
            return new EzvizCaptureResult(picUrl, code, "200".equals(code) ? "抓拍成功" : msg);
        } catch (JsonProcessingException e) {
            return new EzvizCaptureResult(null, "49999", "Failed to parse capture response");
        }
    }

    private EzvizAddDeviceResult parseDeviceAddResult(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String code = root.path("code").asText("49999");
            String message = root.path("msg").asText("未知错误");
            return new EzvizAddDeviceResult(code, message, "200".equals(code));
        } catch (JsonProcessingException e) {
            return new EzvizAddDeviceResult("49999", "Failed to parse response", false);
        }
    }

    private List<EzvizDeviceItem> parseDeviceList(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String code = root.path("code").asText();
            if (!"200".equals(code)) {
                String message = root.path("msg").asText("Ezviz API returned an error");
                log.warn("Ezviz device list API returned non-success code={}, message={}", code, message);
                throw new EzvizApiException("Ezviz API returned an error: " + message, code);
            }
            JsonNode data = root.path("data");
            if (!data.isArray()) return List.of();
            List<EzvizDeviceItem> devices = new ArrayList<>();
            for (JsonNode item : data) {
                devices.add(toDeviceItem(item));
            }
            return devices;
        } catch (JsonProcessingException exception) {
            log.error("Failed to parse Ezviz device list response");
            throw new EzvizApiException("Failed to parse Ezviz API response", exception);
        }
    }

    private List<EzvizCameraItem> parseCameraList(String body, String fallbackDeviceSerial) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String code = root.path("code").asText();
            if (!"200".equals(code)) {
                String message = root.path("msg").asText("Ezviz API returned an error");
                log.warn("Ezviz camera list API returned non-success code={}, message={}", code, message);
                throw new EzvizApiException("Ezviz API returned an error: " + message, code);
            }
            JsonNode data = root.path("data");
            if (data.has("cameras")) data = data.path("cameras");
            else if (data.has("list")) data = data.path("list");
            else if (data.has("items")) data = data.path("items");
            if (!data.isArray()) return List.of();
            List<EzvizCameraItem> cameras = new ArrayList<>();
            for (JsonNode item : data) {
                cameras.add(toCameraItem(item, fallbackDeviceSerial));
            }
            return cameras;
        } catch (JsonProcessingException exception) {
            log.error("Failed to parse Ezviz camera list response");
            throw new EzvizApiException("Failed to parse Ezviz API response", exception);
        }
    }

    private EzvizDeviceItem toDeviceItem(JsonNode item) throws JsonProcessingException {
        String deviceSerial = firstText(item, "deviceSerial", "serial");
        String deviceName = firstText(item, "deviceName", "name");
        String deviceType = mapDeviceType(firstText(item, "deviceType", "type"));
        String model = firstText(item, "model", "deviceModel");
        String onlineStatus = mapOnlineStatus(item);
        Integer channelCount = item.path("channelNumber").isNumber()
                ? item.path("channelNumber").asInt()
                : item.path("channelCount").asInt(1);
        String capabilityJson = item.has("capability") ? objectMapper.writeValueAsString(item.path("capability")) : null;
        return new EzvizDeviceItem(deviceSerial, deviceName, deviceType, model, onlineStatus, channelCount, capabilityJson);
    }

    private EzvizCameraItem toCameraItem(JsonNode item, String fallbackDeviceSerial) {
        String deviceSerial = firstText(item, "deviceSerial", "serial");
        Integer channelNo = item.path("channelNo").isNumber()
                ? item.path("channelNo").asInt()
                : item.path("channel").asInt(item.path("channelId").asInt(1));
        String channelName = firstText(item, "channelName", "cameraName", "name", "deviceName");
        String externalChannelId = firstText(item, "channelId", "cameraId", "id");
        String channelStatus = mapChannelStatus(item);
        return new EzvizCameraItem(
                deviceSerial == null ? fallbackDeviceSerial : deviceSerial,
                channelNo == null || channelNo < 1 ? 1 : channelNo,
                channelName,
                channelStatus,
                externalChannelId
        );
    }

    private String firstText(JsonNode node, String... fields) {
        for (String field : fields) {
            String value = node.path(field).asText(null);
            if (value != null && !value.isBlank()) return value;
        }
        return null;
    }

    private String mapDeviceType(String rawType) {
        if (rawType == null || rawType.isBlank()) return "CAMERA";
        String normalized = rawType.trim().toUpperCase();
        if (normalized.contains("PTZ") || normalized.contains("SPHERE") || normalized.contains("BALL")) return "PTZ_CAMERA";
        if (normalized.contains("NVR")) return "NVR_CHANNEL";
        return "CAMERA";
    }

    private String mapOnlineStatus(JsonNode item) {
        JsonNode statusNode = item.path("status");
        if (statusNode.isNumber()) return statusNode.asInt() == 1 ? "ONLINE" : "OFFLINE";
        String status = statusNode.asText("");
        if ("1".equals(status) || "ONLINE".equalsIgnoreCase(status)) return "ONLINE";
        if ("0".equals(status) || "OFFLINE".equalsIgnoreCase(status)) return "OFFLINE";
        return "UNKNOWN";
    }

    private String mapChannelStatus(JsonNode item) {
        String raw = firstText(item, "status", "onlineStatus", "channelStatus", "cameraStatus");
        if (raw == null || raw.isBlank()) return "UNKNOWN";
        String normalized = raw.trim().toUpperCase();
        if ("1".equals(normalized) || "ONLINE".equals(normalized)) return "ONLINE";
        if ("0".equals(normalized) || "OFFLINE".equals(normalized)) return "OFFLINE";
        if ("-1".equals(normalized) || normalized.contains("UNASSOCIATED") || normalized.contains("UNBOUND")) return "UNASSOCIATED";
        return "UNKNOWN";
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
        } catch (org.springframework.web.client.RestClientException exception) {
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
