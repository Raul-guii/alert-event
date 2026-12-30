package br.dev.raul.alertevent.detection.adapter.out.persistence;

import br.dev.raul.alertevent.detection.application.port.out.PendingEventQueue;
import br.dev.raul.alertevent.shared.domain.EventId;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class PendingEventQueueAdapter implements PendingEventQueue {
    private final JdbcClient jdbc;

    public PendingEventQueueAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<EventId> claimNext() {
        // locks the row and skips rows locked by other workers
        return jdbc.sql("""
                        SELECT event_id FROM event_queue
                        WHERE status = 'PENDING' AND available_at <= now()
                        ORDER BY available_at
                        LIMIT 1
                        FOR UPDATE SKIP LOCKED
                        """)
                .query(UUID.class)
                .optional()
                .map(EventId::new);
    }

    @Override
    public void markDone(EventId id) {
        jdbc.sql("UPDATE event_queue SET status = 'DONE', processed_at = now() WHERE event_id = :id")
                .param("id", id.value())
                .update();
    }

    @Override
    public void markFailed(EventId id, String error) {
        // retries in 30 seconds, gives up on the third attempt
        jdbc.sql("""
                        UPDATE event_queue
                        SET attempts = attempts + 1,
                            status = CASE WHEN attempts + 1 >= 3 THEN 'FAILED' ELSE 'PENDING' END,
                            available_at = now() + INTERVAL '30 seconds',
                            error_message = :error
                        WHERE event_id = :id
                        """)
                .param("error", error)
                .param("id", id.value())
                .update();
    }
}