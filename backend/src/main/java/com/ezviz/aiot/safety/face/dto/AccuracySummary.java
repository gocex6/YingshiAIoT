package com.ezviz.aiot.safety.face.dto;

public record AccuracySummary(
        long totalRecognitions,
        long reviewedCount,
        long correctCount,
        long incorrectCount,
        long pendingCount,
        double accuracyRate,
        double avgSimilarity
) {}
