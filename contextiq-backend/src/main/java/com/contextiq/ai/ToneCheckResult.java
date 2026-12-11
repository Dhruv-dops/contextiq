package com.contextiq.ai;

import java.util.List;

public record ToneCheckResult(
        String tone,
        boolean ok,
        List<String> issues,
        String improvedText
) {}