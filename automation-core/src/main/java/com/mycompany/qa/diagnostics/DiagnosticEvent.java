package com.mycompany.qa.diagnostics;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

public record DiagnosticEvent(
        Instant timestamp,
        String testId,
        String source,
        DiagnosticSeverity severity,
        String message,
        Map<String, String> attributes) {

    public DiagnosticEvent {
        Objects.requireNonNull(timestamp, "timestamp is required");
        Objects.requireNonNull(source, "source is required");
        Objects.requireNonNull(severity, "severity is required");
        Objects.requireNonNull(message, "message is required");

        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }
}