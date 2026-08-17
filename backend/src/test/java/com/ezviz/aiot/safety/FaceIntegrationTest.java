package com.ezviz.aiot.safety;

import com.ezviz.aiot.safety.common.GlobalExceptionHandler;
import com.ezviz.aiot.safety.face.controller.FaceController;
import com.ezviz.aiot.safety.face.dto.*;
import com.ezviz.aiot.safety.face.service.FaceRecognitionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FaceIntegrationTest {

    private MockMvc mockMvc;
    private FaceRecognitionService faceService;

    @BeforeEach
    void setUp() {
        faceService = mock(FaceRecognitionService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new FaceController(faceService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void ensureCollectionReturnsCollectionInfo() throws Exception {
        when(faceService.ensureCollection(1L))
                .thenReturn(new FaceCollectionResponse("COL-001", "智慧工地人脸库", "用于工地工人身份识别"));

        mockMvc.perform(post("/api/face/collection/ensure")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.collectionId").value("COL-001"))
                .andExpect(jsonPath("$.collectionName").value("智慧工地人脸库"));
    }

    @Test
    void registerFaceReturnsFaceId() throws Exception {
        when(faceService.registerWorkerFace(eq(1L), anyString()))
                .thenReturn(new FaceRegistrationResponse("FACE-001"));

        mockMvc.perform(post("/api/face/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"personnelId\":1,\"image\":\"base64...\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faceId").value("FACE-001"));
    }

    @Test
    void deleteFaceReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/face/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void searchFaceReturnsResults() throws Exception {
        when(faceService.identifyWorker(eq(1L), anyString()))
                .thenReturn(new FaceSearchResponse(
                        List.of(new FaceSearchResult("FACE-001", "张三", 0.95)),
                        true));

        mockMvc.perform(post("/api/face/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectId\":1,\"image\":\"base64...\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(true))
                .andExpect(jsonPath("$.results[0].name").value("张三"))
                .andExpect(jsonPath("$.results[0].similarity").value(0.95));
    }

    @Test
    void compareFacesReturnsSimilarity() throws Exception {
        when(faceService.compareFaces(anyString(), anyString()))
                .thenReturn(new FaceCompareResponse(0.88, true));

        mockMvc.perform(post("/api/face/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"image1\":\"base64...\",\"image2\":\"base64...\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.similarity").value(0.88))
                .andExpect(jsonPath("$.samePerson").value(true));
    }

    @Test
    void detectFaceReturnsFaceCount() throws Exception {
        when(faceService.detectFace(anyString()))
                .thenReturn(new FaceDetectResult(3, 1920, 1080));

        mockMvc.perform(post("/api/face/detect")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"image\":\"base64...\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faceCount").value(3));
    }

    @Test
    void identityCheckReturnsResult() throws Exception {
        when(faceService.verifyIdentity("张三", "110101199001011234"))
                .thenReturn(new IdentityCheckResponse(true, "认证通过"));

        mockMvc.perform(post("/api/face/identity/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"张三\",\"certificateNo\":\"110101199001011234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(true));
    }

    @Test
    void identityPictureCheckReturnsResult() throws Exception {
        when(faceService.verifyIdentityWithFace(eq("张三"), eq("110101199001011234"), anyString()))
                .thenReturn(new IdentityPictureCheckResponse(true, 0.92, "人证核验通过"));

        mockMvc.perform(post("/api/face/identity/picture-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"张三\",\"certificateNo\":\"110101199001011234\",\"image\":\"base64...\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.similarity").value(0.92));
    }
}
