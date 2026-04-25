package com.studiesai.content_service.document;


import com.studiesai.content_service.dto.Flashcard;
import com.studiesai.content_service.dto.QuizQuestion;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "study_materials")
public class StudyMaterialDocument { // Representa un material de estudio

    @Id
    private String id;

    @Indexed
    private String userId;

    @Indexed(unique = true)
    private String imageId;

    private List<Flashcard> flashcards;
    private List<QuizQuestion> quiz;
    private String funFact;

    @CreatedDate
    private Instant createdAt;

    // Constructor completo
    public StudyMaterialDocument(String userId, String imageId,
                                 List<Flashcard> flashcards, List<QuizQuestion> quiz,
                                 String funFact) {
        this.userId = userId;
        this.imageId = imageId;
        this.flashcards = flashcards;
        this.quiz = quiz;
        this.funFact = funFact;
    }

    // Getters
    public String getId()                  { return id; }
    public String getUserId()              { return userId; }
    public String getImageId()             { return imageId; }
    public List<Flashcard> getFlashcards() { return flashcards; }
    public List<QuizQuestion> getQuiz()    { return quiz; }
    public String getFunFact()             { return funFact; }
    public Instant getCreatedAt()          { return createdAt; }
}
