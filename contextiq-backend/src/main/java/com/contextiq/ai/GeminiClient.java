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
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);
    private static final int MAX_TRIES = 5;

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public GeminiClient(@Value("${gemini.api-key}") String apiKey,
                        @Value("${gemini.model}") String model,
                        @Value("${gemini.base-url}") String baseUrl) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    // Old way: one prompt only (no system prompt).
    public String generateJson(String prompt, Map<String, Object> schema) {
        return generateJson(null, prompt, schema);
    }

    // New way: rules go in systemPrompt, customer data goes in userPrompt.
    public String generateJson(String systemPrompt, String userPrompt, Map<String, Object> schema) {
        for (int attempt = 1; attempt <= MAX_TRIES; attempt++) {
            try {
                return callGemini(systemPrompt, userPrompt, schema);
            } catch (RestClientResponseException e) {
                int status = e.getStatusCode().value();
                boolean canRetry = (status == 503 || status == 429 || status == 500);
                if (!canRetry || attempt == MAX_TRIES) {
                    throw e;
                }
                log.warn("Gemini returned {} (try {} of {}). Waiting before retry...",
                        status, attempt, MAX_TRIES);
                try {
                    Thread.sleep(attempt * 3000L);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted while waiting", ie);
                }
            }
        }
        throw new IllegalStateException("Gemini call failed");
    }

    @SuppressWarnings("unchecked")
    private String callGemini(String systemPrompt, String userPrompt, Map<String, Object> schema) {
        Map<String, Object> body = new HashMap<>();
        body.put("contents", List.of(Map.of("role", "user",
                "parts", List.of(Map.of("text", userPrompt)))));
        body.put("generationConfig", Map.of(
                "responseMimeType", "application/json",
                "responseSchema", schema));
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            body.put("systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))));
        }

        Map<String, Object> response = restClient.post()
                .uri("/models/{model}:generateContent", model)
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
        Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");

        StringBuilder text = new StringBuilder();
        for (Map<String, Object> part : parts) {
            if (part.get("text") != null) {
                text.append(part.get("text"));
            }
        }
        return text.toString();
    }

}