package com.contextiq.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class GeminiToolClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiToolClient.class);
    private static final int MAX_TRIES = 4;

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public GeminiToolClient(@Value("${gemini.api-key}") String apiKey,
                            @Value("${gemini.model}") String model,
                            @Value("${gemini.base-url}") String baseUrl) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    /** Sends the conversation + tool list. Returns the "content" of Gemini's answer. */
    @SuppressWarnings("unchecked")
    public Map<String, Object> generate(String systemPrompt,
                                        List<Map<String, Object>> contents,
                                        List<Map<String, Object>> toolDeclarations) {
        Map<String, Object> body = new HashMap<>();
        body.put("systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))));
        body.put("contents", contents);
        body.put("tools", List.of(Map.of("functionDeclarations", toolDeclarations)));
        body.put("generationConfig", Map.of("temperature", 0.2));

        for (int attempt = 1; attempt <= MAX_TRIES; attempt++) {
            try {
                Map<String, Object> response = restClient.post()
                        .uri("/models/{model}:generateContent", model)
                        .header("x-goog-api-key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(Map.class);
                List<Map<String, Object>> candidates =
                        (List<Map<String, Object>>) response.get("candidates");
                return (Map<String, Object>) candidates.get(0).get("content");
            } catch (RestClientResponseException e) {
                int status = e.getStatusCode().value();
                boolean canRetry = status == 503 || status == 429 || status == 500;
                if (!canRetry || attempt == MAX_TRIES) {
                    throw e;
                }
                log.warn("Gemini returned {} (try {} of {})", status, attempt, MAX_TRIES);
                try {
                    Thread.sleep(attempt * 3000L);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted", ie);
                }
            }
        }
        throw new IllegalStateException("Gemini call failed");
    }

}