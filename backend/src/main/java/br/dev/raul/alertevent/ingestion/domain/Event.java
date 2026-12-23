package br.dev.raul.alertevent.ingestion.domain;

import br.dev.raul.alertevent.shared.domain.Actor;
import br.dev.raul.alertevent.shared.domain.EventId;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

public record Event(
        EventId id,
        int schemaVersion,
        EventType type,
        Instant occurredAt,
        Instant receivedAt,
        String source,
        Actor actor,
        RequestInfo request,
        Map<String, Object> attributes
) {
    public Event {
        Objects.requireNonNull(id);
        Objects.requireNonNull(type);
        Objects.requireNonNull(occurredAt);
        Objects.requireNonNull(receivedAt);
        Objects.requireNonNull(actor);
        if (schemaVersion < 1) {
            throw new IllegalArgumentException("schemaVersion inválida");
        }
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("source é obrigatório");
        }
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }
}