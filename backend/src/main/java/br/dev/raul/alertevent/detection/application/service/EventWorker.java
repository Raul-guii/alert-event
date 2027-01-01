package br.dev.raul.alertevent.detection.application.service;

import br.dev.raul.alertevent.alerting.application.service.AlertService;
import br.dev.raul.alertevent.detection.application.port.out.PendingEventQueue;
import br.dev.raul.alertevent.detection.domain.Rule;
import br.dev.raul.alertevent.ingestion.application.port.out.EventRepository;
import br.dev.raul.alertevent.shared.domain.EventId;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class EventWorker {
    private static final Logger log = LoggerFactory.getLogger(EventWorker.class);

    private final PendingEventQueue queue;
    private final EventRepository events;
    private final AlertService alerts;
    private final TransactionTemplate transaction;
    private final List<Rule> rules;

    public EventWorker(PendingEventQueue queue, EventRepository events, AlertService alerts,
                       TransactionTemplate transaction, List<Rule> rules) {
        this.queue = queue;
        this.events = events;
        this.alerts = alerts;
        this.transaction = transaction;
        this.rules = rules;
    }

    @Scheduled(fixedDelay = 1000)
    public void processNext() {
        var claimed = new AtomicReference<EventId>();
        try {
            transaction.executeWithoutResult(status -> queue.claimNext().ifPresent(id -> {
                claimed.set(id);
                var event = events.findById(id).orElseThrow();
                log.info("Processed event {} of type {}", id.value(), event.type());

                var recent = events.findRecent(event.source(), event.actor().ip(),
                        event.occurredAt().minus(Duration.ofMinutes(5)), event.occurredAt());

                rules.forEach(rule -> rule.evaluate(event, recent).ifPresent(alerts::handle));

                queue.markDone(id);
            }));
        } catch (RuntimeException e) {
            if (claimed.get() == null) {
                throw e;
            }
            // runs after the rollback, so the failure is not lost
            queue.markFailed(claimed.get(), e.toString());
        }
    }
}