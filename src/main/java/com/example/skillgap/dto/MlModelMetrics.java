package com.example.skillgap.dto;

public record MlModelMetrics(
        String status,
        String algorithm,
        int trainingExamples,
        int categories,
        int validationExamples,
        double accuracy,
        double macroF1,
        String message
) {
}