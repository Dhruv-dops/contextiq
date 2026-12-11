package com.contextiq.ai;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent")
public class ToneCheckController {

    private final ToneCheckService service;

    public ToneCheckController(ToneCheckService service) {
        this.service = service;
    }

    @PostMapping("/tone-check")
    public ToneCheckResult check(@Valid @RequestBody ToneCheckRequest request) {
        return service.check(request.text());
    }

}