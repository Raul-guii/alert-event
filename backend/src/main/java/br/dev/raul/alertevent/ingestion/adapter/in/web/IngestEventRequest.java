package br.dev.raul.alertevent.ingestion.adapter.in.web;

import br.dev.raul.alertevent.ingestion.domain.EventType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record IngestEventRequest(
        @NotNull UUID eventId,
        @Min(1) @Max(1) int schemaVersion,
        @NotNull EventType type,
        @NotNull Instant occurredAt,
        @NotNull @Valid ActorData actor,
        @Valid RequestData request,
        Map<String, @NotNull Object> attributes
) {
    public record ActorData(@NotBlank @Size(max = 45) String ip,
                            @Size(max = 100) String accountId) {}

    public record RequestData(@NotBlank @Size(max = 10) String method,
                              @NotBlank @Size(max = 500) String path) {}
}
