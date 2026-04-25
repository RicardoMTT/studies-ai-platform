package com.studiesai.content_service.controller;

import com.studiesai.content_service.document.StudyMaterialDocument;
import com.studiesai.content_service.service.StudyMaterialService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/materials")
public class StudyMaterialController {



    private final StudyMaterialService service;

    public StudyMaterialController(StudyMaterialService service) {
        this.service = service;
    }

    // GET /api/v1/materials/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<StudyMaterialDocument>> getByUser(@PathVariable String userId) {
        List<StudyMaterialDocument> materials = service.getByUserId(userId);
        if (materials.isEmpty()) {
            return ResponseEntity.noContent().build(); // 204
        }
        return ResponseEntity.ok(materials); // 200
    }

    // GET /api/v1/materials/image/{imageId}
    @GetMapping("/image/{imageId}")
    public ResponseEntity<StudyMaterialDocument> getByImage(@PathVariable String imageId) {
        System.out.println("imageId: " + imageId);
        return ResponseEntity.ok(service.getByImageId(imageId));
    }

}
