package br.dev.raul.alertevent.ingestion.application.port.out;

import br.dev.raul.alertevent.shared.domain.EventId;

public interface EventQueue {
    void enqueue(EventId id);
}