package br.dev.raul.alertevent.alerting.domain;

import java.time.Instant;
import java.util.Objects;

public record AlertAction(AlertActionType type, Instant at, String by, String detail) {
    public static final String SYSTEM = "system";

    public AlertAction {
        Objects.requireNonNull(type);
        Objects.requireNonNull(at);
        if (by == null || by.isBlank()) {
            throw new IllegalArgumentException("by is required");
        }
        // detail is optional
    }
}