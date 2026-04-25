package com.studiesai.ingestion_service.controller;

import com.studiesai.ingestion_service.service.NoteIngestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notes")
public class NoteController {

    private final NoteIngestionService ingestionService;

    public NoteController(NoteIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadNote(
            @RequestParam("userId") String userId,
            @RequestParam("file") MultipartFile file) {

        // Delegamos la lógica al servicio principal
        String imageId = ingestionService.processAndDispatch(userId, file);


        return ResponseEntity.accepted().body(Map.of(
                "imageId", imageId,
                "message", "Imagen recibida, procesando..."
        ));

    }
}
