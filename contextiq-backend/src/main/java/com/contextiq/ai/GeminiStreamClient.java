package com.contextiq.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Component
public class GeminiStreamClient {

    private final RestClient restClient;
    private final String apiKey;
    private final String model;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public GeminiStreamClient(@Value("${gemini.api-key}") String apiKey,
                              @Value("${gemini.model}") String model,
                              @Value("${gemini.base-url}") String baseUrl) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    /** Sends the prompt and calls onToken for every piece of text Gemini streams back. */
    public void streamText(String prompt, Consumer<String> onToken) {
        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of("temperature", 0.3));

        restClient.post()
                .uri("/models/{model}:streamGenerateContent?alt=sse", model)
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange((request, response) -> {
                    if (response.getStatusCode().isError()) {
                        throw new IllegalStateException(
                                "Gemini returned " + response.getStatusCode().value());
                    }
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(response.getBody(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (!line.startsWith("data:")) {
                                continue;
                            }
                            String data = line.substring(5).trim();
                            if (data.isEmpty()) {
                                continue;
                            }
                            JsonNode parts = mapper.readTree(data)
                                    .path("candidates").path(0).path("content").path("parts");
                            for (JsonNode part : parts) {
                                String text = part.path("text").asText("");
                                if (!text.isEmpty()) {
                                    onToken.accept(text);
                                }
                            }
                        }
                    }
                    return null;
                });
    }

}