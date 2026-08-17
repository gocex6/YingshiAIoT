package com.ezviz.aiot.safety;

import com.ezviz.aiot.safety.aidetection.controller.FireDetectionController;
import com.ezviz.aiot.safety.aidetection.controller.HelmetDetectionController;
import com.ezviz.aiot.safety.aidetection.controller.VestDetectionController;
import com.ezviz.aiot.safety.aidetection.dto.*;
import com.ezviz.aiot.safety.aidetection.service.FireDetectionService;
import com.ezviz.aiot.safety.aidetection.service.HelmetDetectionService;
import com.ezviz.aiot.safety.aidetection.service.VestDetectionService;
import com.ezviz.aiot.safety.common.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DetectionIntegrationTest {

    private MockMvc fireMockMvc;
    private MockMvc helmetMockMvc;
    private MockMvc vestMockMvc;
    private FireDetectionService fireService;
    private HelmetDetectionService helmetService;
    private VestDetectionService vestService;

    @BeforeEach
    void setUp() {
        fireService = mock(FireDetectionService.class);
        helmetService = mock(HelmetDetectionService.class);
        vestService = mock(VestDetectionService.class);
        var handler = new GlobalExceptionHandler();
        fireMockMvc = MockMvcBuilders.standaloneSetup(new FireDetectionController(fireService)).setControllerAdvice(handler).build();
        helmetMockMvc = MockMvcBuilders.standaloneSetup(new HelmetDetectionController(helmetService)).setControllerAdvice(handler).build();
        vestMockMvc = MockMvcBuilders.standaloneSetup(new VestDetectionController(vestService)).setControllerAdvice(handler).build();
    }

    @Test
    void fireDetectionReturnsResult() throws Exception {
        when(fireService.detect(any(AiDetectionRequest.class)))
                .thenReturn(new AiDetectionResponse(true, "fire_smoke_detection", 2, "{\"result\":1}", 1L));

        fireMockMvc.perform(post("/api/detect/fire")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"image\":\"base64...\",\"projectId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.detected").value(true))
                .andExpect(jsonPath("$.detectionType").value("fire_smoke_detection"))
                .andExpect(jsonPath("$.targetCount").value(2))
                .andExpect(jsonPath("$.recordId").value(1));
    }

    @Test
    void helmetDetectionReturnsResult() throws Exception {
        when(helmetService.detect(any(AiDetectionRequest.class)))
                .thenReturn(new AiDetectionResponse(true, "helmet_detection", 1, null, 2L));

        helmetMockMvc.perform(post("/api/detect/helmet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"image\":\"base64...\",\"projectId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.detected").value(true))
                .andExpect(jsonPath("$.detectionType").value("helmet_detection"))
                .andExpect(jsonPath("$.recordId").value(2));
    }

    @Test
    void vestDetectionReturnsResult() throws Exception {
        when(vestService.detect(any(AiDetectionRequest.class)))
                .thenReturn(new AiDetectionResponse(true, "refectives_clothes_detection", 5, null, 3L));

        vestMockMvc.perform(post("/api/detect/vest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"image\":\"base64...\",\"projectId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.detected").value(true))
                .andExpect(jsonPath("$.detectionType").value("refectives_clothes_detection"))
                .andExpect(jsonPath("$.targetCount").value(5));
    }

    @Test
    void detectionRejectsMissingImage() throws Exception {
        fireMockMvc.perform(post("/api/detect/fire")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectId\":1}"))
                .andExpect(status().isBadRequest());
    }
}
