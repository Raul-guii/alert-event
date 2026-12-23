package br.dev.raul.alertevent.alerting.domain;

import br.dev.raul.alertevent.detection.domain.Finding;
import br.dev.raul.alertevent.shared.domain.Actor;
import br.dev.raul.alertevent.shared.domain.Confidence;
import br.dev.raul.alertevent.shared.domain.EventId;
import br.dev.raul.alertevent.shared.domain.Hypothesis;
import br.dev.raul.alertevent.shared.domain.Severity;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AlertTest {

    private static final Instant T1 = Instant.parse("2026-12-23T14:00:00Z");
    private static final Instant T2 = T1.plusSeconds(60);
    private static final Instant T3 = T1.plusSeconds(120);

    private final EventId a = new EventId(UUID.randomUUID());
    private final EventId b = new EventId(UUID.randomUUID());
    private final EventId c = new EventId(UUID.randomUUID());

    private Finding finding(Severity severity, Set<EventId> evidence, Instant first, Instant last) {
        return new Finding("BRUTE_FORCE_LOGIN", severity, "Brute force", "Repeated failures",
                "button-security", new Actor("203.0.113.42", null), evidence, List.of(), first, last);
    }

    private Alert openAlert() {
        return Alert.open(finding(Severity.HIGH, Set.of(a, b), T2, T2), null);
    }

    @Test
    void opensWithOpenStatus() {
        Alert alert = openAlert();

        assertThat(alert.status()).isEqualTo(AlertStatus.OPEN);
        assertThat(alert.eventCount()).isEqualTo(2);
    }

    @Test
    void mergesNewEvidenceWithoutDuplicates() {
        Alert alert = openAlert();

        alert.add(finding(Severity.HIGH, Set.of(b, c), T1, T3));

        assertThat(alert.eventCount()).isEqualTo(3);
        assertThat(alert.firstSeen()).isEqualTo(T1);
        assertThat(alert.lastSeen()).isEqualTo(T3);
    }

    @Test
    void keepsHighestSeverity() {
        Alert alert = openAlert();

        alert.add(finding(Severity.LOW, Set.of(c), T3, T3));

        assertThat(alert.severity()).isEqualTo(Severity.HIGH);
    }

    @Test
    void followsStatusFlow() {
        Alert alert = openAlert();

        alert.changeStatus(AlertStatus.INVESTIGATING, "raul", T2);
        alert.changeStatus(AlertStatus.RESOLVED, "raul", T3);

        assertThat(alert.status()).isEqualTo(AlertStatus.RESOLVED);
        assertThat(alert.timeline()).hasSize(2);
    }

    @Test
    void rejectsSkippingInvestigation() {
        Alert alert = openAlert();

        assertThatThrownBy(() -> alert.changeStatus(AlertStatus.RESOLVED, "raul", T3))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void resolvedAlertRejectsEvidence() {
        Alert alert = openAlert();
        alert.changeStatus(AlertStatus.INVESTIGATING, "raul", T2);
        alert.changeStatus(AlertStatus.RESOLVED, "raul", T3);

        assertThatThrownBy(() -> alert.add(finding(Severity.HIGH, Set.of(c), T3, T3)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsHypothesisWithUnknownEvidence() {
        Hypothesis hypothesis = new Hypothesis("Password guessing", Confidence.HIGH, Set.of(c));

        assertThatThrownBy(() -> new Finding("BRUTE_FORCE_LOGIN", Severity.HIGH, "Brute force",
                "Repeated failures", "button-security", new Actor("203.0.113.42", null),
                Set.of(a), List.of(hypothesis), T1, T1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void doesNotExposeEvidenceForChanges() {
        Alert alert = openAlert();

        assertThatThrownBy(() -> alert.evidence().add(c))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}