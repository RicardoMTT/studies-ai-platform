package com.studiesai.content_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StudyMaterialEvent(
        String userId,
        String imageId,
        List<Flashcard> flashcards,
        List<QuizQuestion> quiz,
        String funFact
) {
}
