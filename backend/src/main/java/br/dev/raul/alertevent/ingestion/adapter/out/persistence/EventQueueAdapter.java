package br.dev.raul.alertevent.ingestion.adapter.out.persistence;

import br.dev.raul.alertevent.ingestion.application.port.out.EventQueue;
import br.dev.raul.alertevent.shared.domain.EventId;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class EventQueueAdapter implements EventQueue {
    private final JdbcClient jdbc;

    public EventQueueAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void enqueue(EventId id) {
        // other columns use the table defaults
        jdbc.sql("INSERT INTO event_queue (event_id) VALUES (:eventId)")
                .param("eventId", id.value())
                .update();
    }
}