package com.studiesai.ingestion_service.repository;

import org.springframework.web.multipart.MultipartFile;

public interface StorageRepository {

    /**
     * Sube una imagen al almacenamiento en la nube.
     * * @param imageId El identificador único generado para la imagen.
     * @param file El archivo recibido desde el frontend.
     * @return La URL absoluta donde quedó almacenada la imagen.
     */
    String uploadImage(String imageId, MultipartFile file);
}
