package com.studiesai.cognitive_service.service;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.studiesai.cognitive_service.dto.StudyMaterial;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class OpenAiService {


    private static final Logger log = LoggerFactory.getLogger(OpenAiService.class);
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    private final BlobServiceClient blobServiceClient;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String containerName;

    public OpenAiService(
            BlobServiceClient blobServiceClient,
            RestTemplateBuilder restTemplateBuilder,
            ObjectMapper objectMapper,
            @Value("${openai.api-key}") String apiKey,
            @Value("${azure.storage.container-name:student-notes}") String containerName) {

        this.blobServiceClient = blobServiceClient;
        this.restTemplate = restTemplateBuilder.build();
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.containerName = containerName;
    }

    public StudyMaterial analyzeNote(String imageId, String blobUrl) {
        log.info("Iniciando análisis de la imagen: {}", imageId);
        try {
            byte[] imageBytes = downloadImage(blobUrl);
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            String mimeType = blobUrl.toLowerCase().contains(".png") ? "image/png" : "image/jpeg";
            String dataUrl = "data:" + mimeType + ";base64," + base64Image;


            String prompt = """
                Eres un experto pedagogo y científico especializado en crear material de estudio efectivo para estudiantes hispanohablantes de todos los niveles educativos (primaria, secundaria y universidad).
                
                Tu tarea es analizar la imagen de estos apuntes escolares manuscritos y extraer el conocimiento clave para convertirlo en material de estudio interactivo.
                
                INSTRUCCIONES DE ANÁLISIS:
                - Lee con atención todo el texto visible, incluyendo títulos, subtítulos, esquemas y diagramas.
                - Identifica los conceptos principales, definiciones, fórmulas y relaciones causales.
                - Adapta automáticamente la complejidad del lenguaje al nivel del contenido detectado.
                - Si hay texto ilegible o ambiguo, infiere por contexto y omite lo que no puedas interpretar con confianza.
                - Todo el contenido generado debe estar en español.
                
                REGLAS DE PRECISIÓN CIENTÍFICA (crítico):
                - Tu rol es de pedagogo experto, no de copista: extrae el CONOCIMIENTO, no el texto literal.
                - Antes de escribir cualquier término técnico o científico, verifica internamente que esté escrito correctamente.
                - Si el estudiante escribió mal un término en sus apuntes (ej: "metonfase" en lugar de "metafase"), usa SIEMPRE la forma correcta en tu respuesta.
                - Si no estás seguro de la escritura correcta de un término, omítelo — nunca adivines ni copies el error.
                - Las respuestas deben reflejar conocimiento verificado, no transcripción literal de la imagen.
                
                REGLAS PARA LAS FLASHCARDS (genera entre 3 y 5, según el contenido):
                - Genera SOLO las flashcards que el contenido de la imagen justifique.
                - Si la imagen tiene poco texto o pocos conceptos, genera 3 (no rellenes con conceptos triviales o repetidos).
                - Si el contenido es rico y denso, genera hasta 5.
                - NUNCA inventes información que no esté en la imagen o no se pueda inferir directamente de ella.
                - Prefiere menos flashcards de alta calidad que más flashcards mediocres.
                - Cada pregunta debe evaluar UN solo concepto concreto (no preguntes dos cosas a la vez).
                - Las preguntas deben ir de lo más importante a lo más específico.
                - Las respuestas deben ser concisas (máximo 2 oraciones), claras y memorables.
                - Prioriza definiciones, fórmulas, fechas clave, causas/consecuencias y procesos.
                
                REGLAS PARA EL QUIZ (genera entre 2 y 3, según el contenido):
                - Si el contenido no da para 3 preguntas distintas de calidad, genera 2.
                - NUNCA repitas en el quiz lo mismo que ya preguntaste en una flashcard de forma idéntica.
                - Cada pregunta debe tener exactamente 4 opciones (A, B, C, D).
                - Solo UNA opción es correcta; las otras 3 deben ser plausibles (no obviamente falsas).
                - El campo correctIndex es el índice (0-3) de la opción correcta dentro del array options.
                - La explicación debe decir POR QUÉ la respuesta correcta es correcta, no solo repetirla.
                - Varía el tipo: incluye al menos una pregunta conceptual, una de aplicación y una de análisis.
                - Verifica que todos los términos en las opciones estén escritos correctamente.
                
                REGLAS PARA EL FUN FACT:
                - Debe ser un dato sorprendente, curioso o contraintuitivo relacionado con el tema.
                - Debe motivar al estudiante a querer saber más, no ser una definición aburrida.
                - Máximo 2 oraciones. Puede incluir una comparación o analogía memorable.
                - Verifica que cualquier dato numérico o nombre propio que incluyas sea correcto.
                
                FORMATO DE RESPUESTA — devuelve ÚNICAMENTE este JSON sin ningún texto adicional, sin backticks, sin explicaciones:
                {
                  "flashcards": [
                    {"question": "...", "answer": "..."},
                    {"question": "...", "answer": "..."},
                    {"question": "...", "answer": "..."}
                  ],
                  "quiz": [
                    {
                      "question": "...",
                      "options": ["...", "...", "...", "..."],
                      "correctIndex": 0,
                      "explanation": "..."
                    },
                    {
                      "question": "...",
                      "options": ["...", "...", "...", "..."],
                      "correctIndex": 1,
                      "explanation": "..."
                    }
                  ],
                  "funFact": "..."
                }
            """;

            // Estructura multimodal de OpenAI (vision)
            Map<String, Object> requestBody = Map.of(
                    "model", "gpt-4o",
                    "messages", List.of(
                            Map.of(
                                    "role", "user",
                                    "content", List.of(
                                            Map.of(
                                                    "type", "text",
                                                    "text", prompt
                                            ),
                                            Map.of(
                                                    "type", "image_url",
                                                    "image_url", Map.of("url", dataUrl)
                                            )
                                    )
                            )
                    ),
                    "max_tokens", 2000,
                    "response_format", Map.of("type", "json_object") // Fuerza JSON puro
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey); // Authorization: Bearer sk-...
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            log.info("Llamando a OpenAI para análisis de la imagen: {}", imageId);
            ResponseEntity<String> response = restTemplate.postForEntity(
                    OPENAI_API_URL,
                    entity,
                    String.class
            );

            // Extraer el texto de la respuesta de OpenAI
            var rootNode = objectMapper.readTree(response.getBody());
            String extractedJson = rootNode
                    .path("choices").get(0)
                    .path("message")
                    .path("content").asText();

            StudyMaterial generatedMaterial = objectMapper.readValue(extractedJson, StudyMaterial.class);

            return new StudyMaterial(
                    null, // userId lo inyecta el orquestador
                    imageId,
                    generatedMaterial.flashcards(),
                    generatedMaterial.quiz(),
                    generatedMaterial.funFact()
            );

        } catch (Exception e) {
            log.error("Fallo al procesar la imagen con OpenAI: {}", e.getMessage(), e);
            throw new RuntimeException("Fallo al procesar la imagen con IA", e);
        }
    }

    private byte[] downloadImage(String blobUrl) {
        String blobName = blobUrl.substring(blobUrl.lastIndexOf('/') + 1);
        BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(containerName);
        BlobClient blobClient = containerClient.getBlobClient(blobName);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        blobClient.downloadStream(outputStream);
        return outputStream.toByteArray();
    }

}
