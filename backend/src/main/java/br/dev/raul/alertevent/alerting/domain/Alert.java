package br.dev.raul.alertevent.alerting.domain;

import br.dev.raul.alertevent.detection.domain.Finding;
import br.dev.raul.alertevent.shared.domain.Actor;
import br.dev.raul.alertevent.shared.domain.EventId;
import br.dev.raul.alertevent.shared.domain.Hypothesis;
import br.dev.raul.alertevent.shared.domain.Severity;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class Alert {
    private final UUID id;
    private final String ruleId;
    private final String title;
    private final String message;
    private final String source;
    private final Actor subject;
    private final GeoOrigin origin; // may be null
    private final Set<EventId> evidence;
    private final List<AlertAction> timeline = new ArrayList<>();
    private List<Hypothesis> hypotheses;
    private Severity severity;
    private AlertStatus status = AlertStatus.OPEN;
    private Instant firstSeen;
    private Instant lastSeen;

    private Alert(UUID id, Finding finding, GeoOrigin origin) {
        this.id = id;
        this.ruleId = finding.ruleId();
        this.title = finding.title();
        this.message = finding.message();
        this.source = finding.source();
        this.subject = finding.subject();
        this.origin = origin;
        this.evidence = new LinkedHashSet<>(finding.evidence());
        this.hypotheses = finding.hypotheses();
        this.severity = finding.severity();
        this.firstSeen = finding.firstSeen();
        this.lastSeen = finding.lastSeen();
    }

    public static Alert restore(UUID id, Finding snapshot, GeoOrigin origin, AlertStatus status) {
        var alert = new Alert(id, snapshot, origin);
        alert.status = status;
        return alert;
    }

    public static Alert open(Finding finding, GeoOrigin origin) {
        return new Alert(UUID.randomUUID(), Objects.requireNonNull(finding), origin);
    }

    public void add(Finding finding) {
        if (status == AlertStatus.RESOLVED) {
            throw new IllegalStateException("resolved alert cannot receive evidence");
        }
        evidence.addAll(finding.evidence());
        hypotheses = finding.hypotheses();
        if (finding.severity().compareTo(severity) > 0) {
            severity = finding.severity();
        }
        if (finding.firstSeen().isBefore(firstSeen)) {
            firstSeen = finding.firstSeen();
        }
        if (finding.lastSeen().isAfter(lastSeen)) {
            lastSeen = finding.lastSeen();
        }
    }

    public void changeStatus(AlertStatus next, String by, Instant at) {
        if (!status.canTransitionTo(next)) {
            throw new IllegalStateException("invalid transition: " + status + " -> " + next);
        }
        timeline.add(new AlertAction(AlertActionType.STATUS_CHANGED, at, by, status + " -> " + next));
        status = next;
    }

    public UUID id() { return id; }
    public String ruleId() { return ruleId; }
    public String title() { return title; }
    public String message() { return message; }
    public String source() { return source; }
    public Actor subject() { return subject; }
    public GeoOrigin origin() { return origin; }
    public Severity severity() { return severity; }
    public AlertStatus status() { return status; }
    public Instant firstSeen() { return firstSeen; }
    public Instant lastSeen() { return lastSeen; }
    public int eventCount() { return evidence.size(); }
    public Set<EventId> evidence() { return Set.copyOf(evidence); }
    public List<Hypothesis> hypotheses() { return hypotheses; }
    public List<AlertAction> timeline() { return List.copyOf(timeline); }
}