package br.dev.raul.alertevent.detection.application.port.out;

import br.dev.raul.alertevent.shared.domain.EventId;
import java.util.Optional;

public interface PendingEventQueue {
    Optional<EventId> claimNext();
    void markDone(EventId id);
    void markFailed(EventId id, String error);
}