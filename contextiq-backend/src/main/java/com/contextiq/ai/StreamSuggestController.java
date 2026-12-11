package com.contextiq.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/api/agent/tickets")
public class StreamSuggestController {

    private static final Logger log = LoggerFactory.getLogger(StreamSuggestController.class);

    private final StreamingSuggestionService service;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public StreamSuggestController(StreamingSuggestionService service) {
        this.service = service;
    }

    @GetMapping(value = "/{id}/suggest-reply/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@PathVariable Long id) {
        SseEmitter emitter = new SseEmitter(120_000L);

        executor.execute(() -> {
            try {
                service.stream(id, (event, data) ->
                        emitter.send(SseEmitter.event().name(event).data(data)));
                emitter.complete();
            } catch (Exception e) {
                log.warn("Streaming failed for ticket {}: {}", id, e.getMessage());
                String message = e instanceof ResponseStatusException r && r.getStatusCode() == HttpStatus.NOT_FOUND
                        ? "Ticket not found"
                        : "The AI could not write a reply right now. Please try again.";
                try {
                    emitter.send(SseEmitter.event().name("error").data(Map.of("message", message)));
                } catch (Exception ignored) {
                    // the browser already left
                }
                emitter.complete();
            }
        });

        return emitter;
    }

}