package com.studiesai.ingestion_service.repository;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class AzureBlobStorageRepository implements StorageRepository{
    private final BlobServiceClient blobServiceClient;
    private final String containerName;

    // Inyectamos el cliente de Azure y el nombre del contenedor desde el application.yml
    public AzureBlobStorageRepository(
            BlobServiceClient blobServiceClient,
            @Value("${azure.storage.container-name:student-notes}") String containerName) {
        this.blobServiceClient = blobServiceClient;
        this.containerName = containerName;
    }

    @Override
    public String uploadImage(String imageId, MultipartFile file) {
        try {
            // 1. Obtener referencia al contenedor (carpeta raíz en Azure)
            BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(containerName);

            // Opcional: Crear el contenedor si no existe (útil en entornos de dev) con el nombre de la variable de entorno que se llama container-name
            if (!containerClient.exists()) {
                containerClient.create();
            }

            // 2. Determinar la extensión del archivo para mantener el formato original
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg"; // fallback por defecto

            String blobName = imageId + extension;

            // 3. Obtener el cliente específico para este archivo y subirlo
            BlobClient blobClient = containerClient.getBlobClient(blobName);

            // El 'true' al final indica que sobreescribirá el archivo si ya existe un blob con ese nombre
            blobClient.upload(file.getInputStream(), file.getSize(), true);

            // 4. Retornar la URL pública o el URI interno del Blob
            return blobClient.getBlobUrl();

        } catch (IOException e) {
            // Idealmente lanzar una excepción personalizada de tu dominio (ej. StorageException)
            throw new RuntimeException("Error al leer el stream de la imagen del cuaderno", e);
        } catch (Exception e) {
            throw new RuntimeException("Error de comunicación con Azure Blob Storage", e);
        }
    }
}
