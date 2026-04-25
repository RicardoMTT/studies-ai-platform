package com.studiesai.cognitive_service.dto;

import java.util.List;

public record StudyMaterial(String userId,
                            String imageId,
                            List<Flashcard> flashcards,
                            List<QuizQuestion> quiz,
                            String funFact) {
}


