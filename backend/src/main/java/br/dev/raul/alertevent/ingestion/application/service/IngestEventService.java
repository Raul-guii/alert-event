package br.dev.raul.alertevent.ingestion.application.service;

import br.dev.raul.alertevent.ingestion.application.port.in.IngestEventUseCase;
import br.dev.raul.alertevent.ingestion.application.port.out.*;
import br.dev.raul.alertevent.ingestion.domain.Event;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IngestEventService implements IngestEventUseCase {
    private final EventRepository events;
    private final EventQueue queue;
    private final Clock clock;

    public IngestEventService(EventRepository events, EventQueue queue, Clock clock) {
        this.events = events;
        this.queue = queue;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Result ingest(Command c) {
        if (events.existsById(c.id())) {
            return Result.DUPLICATE;
        }
        var event = new Event(c.id(), c.schemaVersion(), c.type(), c.occurredAt(),
                clock.instant(), c.source(), c.actor(), c.request(), c.attributes());
        events.save(event);
        queue.enqueue(event.id());
        return Result.ACCEPTED;
    }
}