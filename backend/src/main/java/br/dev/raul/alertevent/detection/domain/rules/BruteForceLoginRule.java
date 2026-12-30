package br.dev.raul.alertevent.detection.domain.rules;

import br.dev.raul.alertevent.detection.domain.*;
import br.dev.raul.alertevent.ingestion.domain.*;
import br.dev.raul.alertevent.shared.domain.*;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BruteForceLoginRule implements Rule {
    private static final int THRESHOLD = 5;
    private static final Duration WINDOW = Duration.ofMinutes(5);

    @Override
    public String id() {
        return "BRUTE_FORCE_LOGIN";
    }

    @Override
    public Optional<Finding> evaluate(Event current, List<Event> recent) {
        if (current.type() != EventType.LOGIN_FAILED) {
            return Optional.empty();
        }
        var start = current.occurredAt().minus(WINDOW);

        var failures = Stream.concat(recent.stream(), Stream.of(current))
                .filter(e -> e.type() == EventType.LOGIN_FAILED)
                .filter(e -> e.source().equals(current.source()))
                .filter(e -> e.actor().equals(current.actor()))
                .filter(e -> !e.occurredAt().isBefore(start)
                        && !e.occurredAt().isAfter(current.occurredAt()))
                .toList();

        var evidence = failures.stream().map(Event::id).collect(Collectors.toSet());
        if (evidence.size() < THRESHOLD) {
            return Optional.empty();
        }
        var firstSeen = failures.stream()
                .map(Event::occurredAt)
                .min(Comparator.naturalOrder())
                .orElseThrow();

        var hypothesis = new Hypothesis("Someone may be guessing the password",
                Confidence.MEDIUM, evidence);

        return Optional.of(new Finding(id(), Severity.HIGH, "Possible brute-force attack",
                evidence.size() + " failed logins in 5 minutes", current.source(),
                current.actor(), evidence, List.of(hypothesis),
                firstSeen, current.occurredAt()));
    }
}