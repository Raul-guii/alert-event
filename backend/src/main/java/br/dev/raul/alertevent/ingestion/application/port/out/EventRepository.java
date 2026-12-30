package br.dev.raul.alertevent.ingestion.application.port.out;

import br.dev.raul.alertevent.ingestion.domain.Event;
import br.dev.raul.alertevent.shared.domain.EventId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface EventRepository {
    void save(Event event);
    boolean existsById(EventId id);
    Optional<Event> findById(EventId id);
    List<Event> findRecent(String source, String ip, Instant from, Instant to);
}