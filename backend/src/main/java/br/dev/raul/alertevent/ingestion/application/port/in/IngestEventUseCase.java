package br.dev.raul.alertevent.ingestion.application.port.in;

import br.dev.raul.alertevent.ingestion.domain.*;
import br.dev.raul.alertevent.shared.domain.*;
import java.time.Instant;
import java.util.Map;

public interface IngestEventUseCase {

    Result ingest(Command command);

    record Command(EventId id, int schemaVersion, EventType type, Instant occurredAt,
                   String source, Actor actor, RequestInfo request,
                   Map<String, Object> attributes) {
    }

    enum Result { ACCEPTED, DUPLICATE }
}