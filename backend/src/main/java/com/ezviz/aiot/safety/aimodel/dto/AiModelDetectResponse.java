package com.ezviz.aiot.safety.aimodel.dto;

import java.util.List;

public record AiModelDetectResponse(
        List<Detection> detections,
        int count,
        double inferenceMs,
        int imageWidth,
        int imageHeight
) {
    public record Detection(
            String className,
            double conf,
            List<Double> bbox
    ) {}
}
