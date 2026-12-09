package com.contextiq.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class EmbeddingClient {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingClient.class);

    private final RestClient restClient;
    private final String model;
    private final int dimensions;

    public EmbeddingClient(
            @Value("${gemini.api-key:}") String apiKey,
            @Value("${gemini.embedding-base-url:https://generativelanguage.googleapis.com/v1beta}") String baseUrl,
            @Value("${gemini.embedding-model:gemini-embedding-001}") String model,
            @Value("${gemini.embedding-dimensions:768}") int dimensions) {
        this.model = model;
        this.dimensions = dimensions;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("x-goog-api-key", apiKey)
                .build();
    }

    /** Embeds many chunk texts (call with at most 100 texts). */
    public List<float[]> embedDocuments(List<String> texts) {
        return embedBatch(texts, "RETRIEVAL_DOCUMENT");
    }

    /** Embeds one search question. */
    public float[] embedQuery(String text) {
        return embedBatch(List.of(text), "RETRIEVAL_QUERY").get(0);
    }

    /** Turns [0.1, 0.2] into the text "[0.1,0.2]" that pgvector understands. */
    public static String toVectorLiteral(float[] v) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < v.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(v[i]);
        }
        return sb.append(']').toString();
    }

    @SuppressWarnings("unchecked")
    private List<float[]> embedBatch(List<String> texts, String taskType) {
        List<Map<String, Object>> requests = new ArrayList<>();
        for (String text : texts) {
            requests.add(Map.of(
                    "model", "models/" + model,
                    "content", Map.of("parts", List.of(Map.of("text", text))),
                    "taskType", taskType,
                    "outputDimensionality", dimensions
            ));
        }
        Map<String, Object> body = Map.of("requests", requests);

        for (int attempt = 1; attempt <= 4; attempt++) {
            try {
                Map<String, Object> response = restClient.post()
                        .uri("/models/" + model + ":batchEmbedContents")
                        .body(body)
                        .retrieve()
                        .body(Map.class);

                List<Map<String, Object>> embeddings = (List<Map<String, Object>>) response.get("embeddings");
                List<float[]> result = new ArrayList<>();
                for (Map<String, Object> e : embeddings) {
                    List<Number> values = (List<Number>) e.get("values");
                    float[] arr = new float[values.size()];
                    for (int i = 0; i < arr.length; i++) arr[i] = values.get(i).floatValue();
                    result.add(arr);
                }
                return result;
            } catch (RestClientResponseException ex) {
                int status = ex.getStatusCode().value();
                boolean retry = status == 429 || status == 500 || status == 503;
                log.warn("Embedding call failed with status {} (attempt {})", status, attempt);
                if (!retry || attempt == 4) throw ex;
                try {
                    Thread.sleep(2000L * attempt);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted", ie);
                }
            }
        }
        throw new IllegalStateException("Embedding failed");
    }

}
