package com.contextiq.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Pattern;

/** Cleans customer text before it goes into an AI prompt. */
public final class PromptGuard {

    private static final Logger log = LoggerFactory.getLogger(PromptGuard.class);
    private static final int MAX_LENGTH = 8000;

    private static final Pattern TICKET_TAG =
            Pattern.compile("</?\\s*ticket\\s*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern CONTROL_CHARS =
            Pattern.compile("[\\p{Cntrl}&&[^\\n\\t]]");
    private static final Pattern SUSPICIOUS = Pattern.compile(
            "ignore (all |your |the )?(previous |above |prior )?(rules|instructions)"
                    + "|reveal (your |the )?(system )?prompt"
                    + "|system prompt|you are now|forget (all |your )?(rules|instructions)"
                    + "|ignora .*instrucciones|revela .*prompt",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private PromptGuard() {
    }

    /** Removes hidden characters, fake <ticket> tags, and cuts very long text. */
    public static String sanitize(String text) {
        if (text == null) {
            return "";
        }
        String t = CONTROL_CHARS.matcher(text).replaceAll("");
        t = TICKET_TAG.matcher(t).replaceAll("[tag removed]");
        if (t.length() > MAX_LENGTH) {
            t = t.substring(0, MAX_LENGTH);
        }
        if (SUSPICIOUS.matcher(t).find()) {
            log.warn("Possible prompt injection found in ticket text");
        }
        return t;
    }

}