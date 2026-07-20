package com.example.appsecverificationtarget.outputhandling;

import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class OutputPreviewService {

    public OutboundMessage buildPreview(String displayName, String comment) {
        String subject = "Customer update for " + displayName;
        String preview = displayName + " wrote: " + comment;
        String body = """
                Account team,

                The latest customer-facing note is ready for review.

                Contact: %s
                Note: %s
                """.formatted(displayName, comment);
        return new OutboundMessage("support-review", subject, preview, body, Instant.now());
    }

    public String buildPlainTextPreview(String displayName, String comment) {
        return displayName + " wrote: " + comment;
    }
}
