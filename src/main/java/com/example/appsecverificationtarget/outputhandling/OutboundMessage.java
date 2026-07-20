package com.example.appsecverificationtarget.outputhandling;

import java.time.Instant;

public record OutboundMessage(
        String channel,
        String subject,
        String preview,
        String body,
        Instant generatedAt
) {
}
