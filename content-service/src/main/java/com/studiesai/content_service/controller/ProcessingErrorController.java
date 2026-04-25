package com.studiesai.content_service.controller;


import com.studiesai.content_service.document.ProcessingFailedDocument;
import com.studiesai.content_service.service.ProcessingErrorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/errors")
public class ProcessingErrorController {

    private final ProcessingErrorService service;

    public ProcessingErrorController(ProcessingErrorService service) {
        this.service = service;
    }

    // GET /api/v1/errors
    @GetMapping
    public ResponseEntity<List<ProcessingFailedDocument>> getAllErrors() {
        return ResponseEntity.ok(service.getAllErrors());
    }

    // GET /api/v1/errors/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ProcessingFailedDocument>> getErrorsByUser(@PathVariable String userId) {
        List<ProcessingFailedDocument> errors = service.getErrorsByUser(userId);
        if (errors.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(errors);
    }
}
