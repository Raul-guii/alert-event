package br.dev.raul.alertevent.detection.domain.rules;

import br.dev.raul.alertevent.ingestion.domain.*;
import br.dev.raul.alertevent.shared.domain.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.*;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class BruteForceLoginRuleTest {

    private static final Instant NOW = Instant.parse("2026-12-29T12:00:00Z");
    private static final String IP = "203.0.113.42";

    private final BruteForceLoginRule rule = new BruteForceLoginRule();

    private Event failure(String ip, long secondsAgo) {
        var time = NOW.minusSeconds(secondsAgo);
        return new Event(new EventId(UUID.randomUUID()), 1, EventType.LOGIN_FAILED,
                time, time, "button-security", new Actor(ip, "u_8f31"), null, Map.of());
    }

    // creates previous failures, 10 seconds apart
    private List<Event> previous(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> failure(IP, i * 10L))
                .toList();
    }

    @Test
    void ignoresFourFailures() {
        assertThat(rule.evaluate(failure(IP, 0), previous(3))).isEmpty();
    }

    @Test
    void detectsFiveFailures() {
        var finding = rule.evaluate(failure(IP, 0), previous(4)).orElseThrow();

        assertThat(finding.evidence()).hasSize(5);
        assertThat(finding.firstSeen()).isEqualTo(NOW.minusSeconds(40));
        assertThat(finding.lastSeen()).isEqualTo(NOW);
    }

    @Test
    void ignoresFailuresOutsideWindow() {
        var recent = new ArrayList<>(previous(3));
        recent.add(failure(IP, 301)); // one second too old

        assertThat(rule.evaluate(failure(IP, 0), recent)).isEmpty();
    }

    @Test
    void ignoresOtherIp() {
        var recent = new ArrayList<>(previous(3));
        recent.add(failure("198.51.100.7", 40));

        assertThat(rule.evaluate(failure(IP, 0), recent)).isEmpty();
    }

    @Test
    void doesNotCountCurrentEventTwice() {
        var current = failure(IP, 0);
        var recent = new ArrayList<>(previous(3));
        recent.add(current);

        assertThat(rule.evaluate(current, recent)).isEmpty();
    }
}