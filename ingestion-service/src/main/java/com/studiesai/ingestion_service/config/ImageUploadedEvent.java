package com.studiesai.ingestion_service.config;

/**
 * Evento que se publica cuando el Ingestion Service ha guardado exitosamente
 * la foto del cuaderno en Azure Blob Storage.
 */
public record ImageUploadedEvent(String userId,
                                 String imageId,
                                 String blobUrl) {

    // Java genera automáticamente por detrás:
    // - El constructor con los tres parámetros
    // - Los métodos de acceso (ej. event.userId())
    // - equals(), hashCode() y toString()
    // - Y hace que todos los campos sean 'private final'
}
