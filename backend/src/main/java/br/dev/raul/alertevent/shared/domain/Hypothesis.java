package br.dev.raul.alertevent.shared.domain;

import java.util.Set;

public record Hypothesis(String description, Confidence confidence, Set<EventId> supportedBy) {
    public Hypothesis {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("description is required");
        }
        if (confidence == null || supportedBy == null || supportedBy.isEmpty()) {
            throw new IllegalArgumentException("confidence and0 supportedBy are required");
        }
        supportedBy = Set.copyOf(supportedBy);
    }
}