package br.dev.raul.alertevent.detection.domain;

import br.dev.raul.alertevent.ingestion.domain.Event;
import java.util.List;
import java.util.Optional;

public interface Rule {
    String id();

    Optional<Finding> evaluate(Event current, List<Event> recent);
}