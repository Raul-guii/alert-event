package br.dev.raul.alertevent.ingestion.application.service;

import br.dev.raul.alertevent.ingestion.application.port.in.IngestEventUseCase.Command;
import br.dev.raul.alertevent.ingestion.application.port.in.IngestEventUseCase.Result;
import br.dev.raul.alertevent.ingestion.application.port.out.EventRepository;
import br.dev.raul.alertevent.ingestion.domain.*;
import br.dev.raul.alertevent.shared.domain.*;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

class IngestEventServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-27T12:00:00Z");

    private final Map<EventId, Event> saved = new HashMap<>();
    private final List<EventId> queued = new ArrayList<>();

    // in-memory replacement for the database
    private final EventRepository repository = new EventRepository() {
        @Override
        public void save(Event event) { saved.put(event.id(), event); }

        @Override
        public boolean existsById(EventId id) { return saved.containsKey(id); }

        @Override
        public Optional<Event> findById(EventId id) { return Optional.ofNullable(saved.get(id)); }

        @Override
        public List<Event> findRecent(String source, String ip, Instant from, Instant to) {
            return List.of(); // not used by these tests
        }
    };

    private final IngestEventService service =
            new IngestEventService(repository, queued::add, Clock.fixed(NOW, ZoneOffset.UTC));

    private final Command command = new Command(new EventId(UUID.randomUUID()), 1,
            EventType.LOGIN_FAILED, NOW.minusSeconds(5), "button-security",
            new Actor("203.0.113.42", null), null, Map.of());

    @Test
    void acceptsAndQueuesNewEvent() {
        assertThat(service.ingest(command)).isEqualTo(Result.ACCEPTED);
        assertThat(queued).containsExactly(command.id());
    }

    @Test
    void setsReceivedAtFromServerClock() {
        service.ingest(command);

        assertThat(saved.get(command.id()).receivedAt()).isEqualTo(NOW);
    }

    @Test
    void doesNotQueueDuplicate() {
        service.ingest(command);

        assertThat(service.ingest(command)).isEqualTo(Result.DUPLICATE);
        assertThat(queued).hasSize(1);
    }
}