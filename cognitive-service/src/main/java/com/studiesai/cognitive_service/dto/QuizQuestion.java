package com.studiesai.cognitive_service.dto;

import java.util.List;

record QuizQuestion(String question, List<String> options, int correctIndex, String explanation) {
}
