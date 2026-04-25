package com.studiesai.content_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record QuizQuestion(
        String question,
        List<String> options,
        int correctIndex,
        String explanation
) {
}
