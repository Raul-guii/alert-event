package br.dev.raul.alertevent.detection.domain;

import br.dev.raul.alertevent.shared.domain.Actor;
import br.dev.raul.alertevent.shared.domain.EventId;
import br.dev.raul.alertevent.shared.domain.Hypothesis;
import br.dev.raul.alertevent.shared.domain.Severity;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record Finding(
        String ruleId,
        Severity severity,
        String title,
        String message,
        String source,
        Actor subject,
        Set<EventId> evidence,
        List<Hypothesis> hypotheses,
        Instant firstSeen,
        Instant lastSeen
) {
    public Finding {
        Objects.requireNonNull(ruleId);
        Objects.requireNonNull(severity);
        Objects.requireNonNull(title);
        Objects.requireNonNull(message);
        Objects.requireNonNull(source);
        Objects.requireNonNull(subject);
        Objects.requireNonNull(firstSeen);
        Objects.requireNonNull(lastSeen);
        if (firstSeen.isAfter(lastSeen)) {
            throw new IllegalArgumentException("firstSeen must not be after lastSeen");
        }
        evidence = Set.copyOf(evidence);
        hypotheses = List.copyOf(hypotheses);

        if (evidence.isEmpty()) {
            throw new IllegalArgumentException("evidence is required");
        }
        for (Hypothesis hypothesis : hypotheses) {
            if (!evidence.containsAll(hypothesis.supportedBy())) {
                throw new IllegalArgumentException("hypothesis uses unknown evidence");
            }
        }
    }
}