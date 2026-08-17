package com.ezviz.aiot.safety.face.client;

import com.ezviz.aiot.safety.config.EzvizProperties;
import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.ezviz.service.EzvizTokenService;
import com.ezviz.aiot.safety.face.dto.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Component
@Profile("!demo-face")
public class EzvizFaceClientImpl implements EzvizFaceClient {

    private static final Logger log = LoggerFactory.getLogger(EzvizFaceClientImpl.class);

    private final EzvizTokenService tokenService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public EzvizFaceClientImpl(EzvizProperties properties, EzvizTokenService tokenService,
                               ObjectMapper objectMapper, RestClient.Builder restClientBuilder) {
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(properties.resolvedApiBaseUrl()).build();
    }

    @Override
    public FaceCollectionResponse createCollection(String collectionName, String collectionDesc) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("setName", collectionName);
        JsonNode data = postForm("/api/lapp/intelligence/face/set/create", form, "create face set");
        return new FaceCollectionResponse(
                data.path("setToken").asText(),
                collectionName,
                collectionDesc
        );
    }

    @Override
    public void deleteCollection(String collectionId) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("setTokens", collectionId);
        postForm("/api/lapp/intelligence/face/set/delete", form, "delete face set");
    }

    @Override
    public FaceRegistrationResponse registerFace(FaceRegistrationRequest request) {
        // Step 1: detect face to get faceToken
        String faceToken = detectFaceAndGetToken(request.image());
        log.info("Detected faceToken={} for name={}", faceToken, request.name());

        // Step 2: register faceToken to the face set
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("faceTokens", faceToken);
        form.add("setToken", request.collectionId());
        if (request.name() != null) {
            form.add("userDatas", "{\"name\":\"" + request.name() + "\"}");
        }
        postForm("/api/lapp/intelligence/face/set/register", form, "register face");
        log.info("Registered faceToken={} to setToken={}", faceToken, request.collectionId());
        return new FaceRegistrationResponse(faceToken);
    }

    @Override
    public void deleteFace(String collectionId, String faceId) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("setToken", collectionId);
        form.add("faceTokens", faceId);
        postForm("/api/lapp/intelligence/face/set/remove", form, "delete face");
    }

    @Override
    public void updateFace(String collectionId, String faceId, String name, String image) {
        // Re-registering with new image: first detect, then update
        String faceToken = detectFaceAndGetToken(image);
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("faceTokens", faceToken);
        form.add("setToken", collectionId);
        if (name != null) {
            form.add("userDatas", "{\"name\":\"" + name + "\"}");
        }
        // Remove old face first
        MultiValueMap<String, String> removeForm = new LinkedMultiValueMap<>();
        removeForm.add("accessToken", token);
        removeForm.add("setToken", collectionId);
        removeForm.add("faceToken", faceId);
        postForm("/api/lapp/intelligence/face/set/remove", removeForm, "remove old face for update");
        postForm("/api/lapp/intelligence/face/set/register", form, "register updated face");
    }

    @Override
    public FaceSearchResponse searchFace(FaceSearchRequest request) {
        // Step 1: detect face to get faceToken
        String faceToken = detectFaceAndGetToken(request.image());
        log.info("Searching with faceToken={} in setToken={}", faceToken, request.collectionId());

        // Step 2: search with faceToken
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("dataType", "2"); // faceToken mode
        form.add("image", faceToken);
        try {
            String operation = objectMapper.writeValueAsString(List.of(
                    java.util.Map.of(
                            "setToken", request.collectionId(),
                            "threshold", (int) (request.threshold() * 100),
                            "matchCount", 0
                    )
            ));
            form.add("operation", operation);
        } catch (JsonProcessingException e) {
            throw new EzvizApiException("Failed to serialize search operation", e);
        }
        form.add("topNum", String.valueOf(request.topN()));
        JsonNode data = postForm("/api/lapp/intelligence/face/analysis/search", form, "search face");

        JsonNode results = data.path("results");
        if (!results.isArray() || results.isEmpty()) {
            return FaceSearchResponse.empty();
        }
        List<FaceSearchResult> list = new ArrayList<>();
        for (JsonNode item : results) {
            String name = item.path("name").asText("");
            if (name.isBlank()) name = item.path("userData").asText("");
            if (name.isBlank()) name = item.path("userDatas").asText("");
            if (name.isBlank()) name = item.path("userInfo").asText("");
            if (name.isBlank()) {
                try {
                    JsonNode ud = item.path("userData");
                    if (ud.isObject()) name = ud.path("name").asText("");
                } catch (Exception ignored) {}
            }
            list.add(new FaceSearchResult(
                    item.path("faceToken").asText(),
                    name,
                    item.path("score").asDouble(0)
            ));
        }
        return new FaceSearchResponse(list, !list.isEmpty());
    }

    @Override
    public FaceDetectResult detectFace(String image) {
        String token = tokenService.getAccessToken();
        String cleanedImage = resolveToBase64(stripBase64Prefix(image));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("dataType", "1");
        form.add("image", cleanedImage);
        JsonNode data = postForm("/api/lapp/intelligence/face/analysis/detect", form, "detect face");

        JsonNode faces = data.path("faces");
        int count = faces.isArray() ? faces.size() : 0;
        int width = 0, height = 0;
        if (faces.isArray() && faces.size() > 0) {
            JsonNode loc = faces.get(0).path("location");
            // location gives face bounding box within image, not image dimensions
        }
        return new FaceDetectResult(count, width, height);
    }

    @Override
    public FaceCompareResponse compareFaces(FaceCompareRequest request) {
        String token = tokenService.getAccessToken();
        String img1 = resolveToBase64(stripBase64Prefix(request.image1()));
        String img2 = resolveToBase64(stripBase64Prefix(request.image2()));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("dataType", "1");
        form.add("image1", img1);
        form.add("image2", img2);
        JsonNode data = postForm("/api/lapp/intelligence/face/analysis/compare", form, "compare faces");
        double similarity = data.path("similarity").asDouble(0);
        boolean samePerson = data.path("samePerson").asBoolean(false) || similarity >= 0.8;
        return new FaceCompareResponse(similarity, samePerson);
    }

    @Override
    public IdentityCheckResponse checkIdentity(IdentityCheckRequest request) {
        String token = tokenService.getAccessToken();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("name", request.name());
        form.add("certificateNo", request.certificateNo());
        JsonNode data = postForm("/api/lapp/intelligence/identity/check", form, "check identity");
        boolean passed = "200".equals(data.path("code").asText())
                || data.path("result").asBoolean(false)
                || "一致".equals(data.path("message").asText(""));
        return new IdentityCheckResponse(passed, data.path("message").asText(""));
    }

    @Override
    public IdentityPictureCheckResponse checkIdentityWithPicture(IdentityPictureCheckRequest request) {
        String token = tokenService.getAccessToken();
        String image = stripBase64Prefix(request.image());
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("name", request.name());
        form.add("certificateNo", request.certificateNo());
        form.add("image", image);
        JsonNode data = postForm("/api/lapp/intelligence/identity/picture/check", form,
                "check identity with picture");
        boolean passed = data.path("result").asBoolean(false);
        double similarity = data.path("similarity").asDouble(0);
        String message = data.path("message").asText("");
        return new IdentityPictureCheckResponse(passed, similarity, message);
    }

    // ── private helpers ──

    private String detectFaceAndGetToken(String image) {
        String token = tokenService.getAccessToken();
        String cleanedImage = resolveToBase64(stripBase64Prefix(image));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("accessToken", token);
        form.add("dataType", "1");
        form.add("image", cleanedImage);
        JsonNode data = postForm("/api/lapp/intelligence/face/analysis/detect", form, "detect face for token");

        JsonNode faces = data.path("faces");
        if (!faces.isArray() || faces.isEmpty()) {
            throw new EzvizApiException("No face detected in image");
        }
        return faces.get(0).path("faceToken").asText();
    }

    private String resolveToBase64(String image) {
        if (image.startsWith("http://") || image.startsWith("https://")) {
            try {
                byte[] bytes = java.net.URI.create(image).toURL().openStream().readAllBytes();
                return java.util.Base64.getEncoder().encodeToString(bytes);
            } catch (Exception e) {
                log.warn("Failed to download image from URL, passing as-is: {}", e.getMessage());
                return image;
            }
        }
        return image;
    }

    private String stripBase64Prefix(String image) {
        if (image != null && image.contains(",") && image.startsWith("data:")) {
            return image.substring(image.indexOf(',') + 1);
        }
        return image;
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
        } catch (EzvizApiException e) {
            throw e;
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
