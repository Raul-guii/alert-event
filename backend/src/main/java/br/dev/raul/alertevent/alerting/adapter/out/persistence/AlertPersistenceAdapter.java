package br.dev.raul.alertevent.alerting.adapter.out.persistence;

import br.dev.raul.alertevent.alerting.application.port.out.AlertRepository;
import br.dev.raul.alertevent.alerting.domain.*;
import br.dev.raul.alertevent.detection.domain.Finding;
import br.dev.raul.alertevent.shared.domain.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AlertPersistenceAdapter implements AlertRepository {
    private final JdbcClient jdbc;

    public AlertPersistenceAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Alert> findUnresolved(Finding f) {
        return jdbc.sql("""
                        SELECT * FROM alerts
                        WHERE rule_id = :rule AND source = :source AND actor_ip = :ip
                          AND actor_account_id IS NOT DISTINCT FROM :account
                          AND status <> 'RESOLVED'
                        ORDER BY last_seen DESC LIMIT 1
                        """)
                .param("rule", f.ruleId())
                .param("source", f.source())
                .param("ip", f.subject().ip())
                .param("account", f.subject().accountId(), Types.VARCHAR)
                .query((rs, row) -> toAlert(rs))
                .optional();
    }

    @Override
    public void save(Alert a) {
        jdbc.sql("""
                        INSERT INTO alerts (id, rule_id, title, message, source, actor_ip,
                            actor_account_id, severity, status, first_seen, last_seen)
                        VALUES (:id, :rule, :title, :message, :source, :ip,
                            :account, :severity, :status, :first, :last)
                        ON CONFLICT (id) DO UPDATE SET
                            severity = EXCLUDED.severity, status = EXCLUDED.status,
                            first_seen = EXCLUDED.first_seen, last_seen = EXCLUDED.last_seen,
                            version = alerts.version + 1
                        """)
                .param("id", a.id())
                .param("rule", a.ruleId())
                .param("title", a.title())
                .param("message", a.message())
                .param("source", a.source())
                .param("ip", a.subject().ip())
                .param("account", a.subject().accountId(), Types.VARCHAR)
                .param("severity", a.severity().name())
                .param("status", a.status().name())
                .param("first", utc(a.firstSeen()))
                .param("last", utc(a.lastSeen()))
                .update();

        a.evidence().forEach(eventId -> jdbc.sql("""
                        INSERT INTO alert_evidence (alert_id, event_id)
                        VALUES (:alert, :event) ON CONFLICT DO NOTHING
                        """)
                .param("alert", a.id())
                .param("event", eventId.value())
                .update());

        jdbc.sql("DELETE FROM alert_hypotheses WHERE alert_id = :id")
                .param("id", a.id())
                .update();

        for (var h : a.hypotheses()) {
            var ids = h.supportedBy().stream()
                    .map(e -> "\"" + e.value() + "\"")
                    .collect(Collectors.joining(",", "[", "]"));
            jdbc.sql("""
                            INSERT INTO alert_hypotheses
                                (alert_id, description, confidence, supported_by)
                            VALUES (:alert, :description, :confidence, CAST(:ids AS jsonb))
                            """)
                    .param("alert", a.id())
                    .param("description", h.description())
                    .param("confidence", h.confidence().name())
                    .param("ids", ids)
                    .update();
        }
    }

    private Alert toAlert(ResultSet rs) throws SQLException {
        var id = rs.getObject("id", UUID.class);

        var evidence = jdbc.sql("SELECT event_id FROM alert_evidence WHERE alert_id = :id")
                .param("id", id)
                .query(UUID.class)
                .list().stream()
                .map(EventId::new)
                .collect(Collectors.toSet());

        var hypotheses = jdbc.sql("""
                        SELECT description, confidence,
                               (SELECT string_agg(value, ',')
                                FROM jsonb_array_elements_text(supported_by)) AS ids
                        FROM alert_hypotheses WHERE alert_id = :id
                        """)
                .param("id", id)
                .query((h, row) -> new Hypothesis(
                        h.getString("description"),
                        Confidence.valueOf(h.getString("confidence")),
                        Arrays.stream(h.getString("ids").split(","))
                                .map(v -> new EventId(UUID.fromString(v)))
                                .collect(Collectors.toSet())))
                .list();

        var snapshot = new Finding(rs.getString("rule_id"),
                Severity.valueOf(rs.getString("severity")),
                rs.getString("title"), rs.getString("message"), rs.getString("source"),
                new Actor(rs.getString("actor_ip"), rs.getString("actor_account_id")),
                evidence, hypotheses,
                rs.getObject("first_seen", OffsetDateTime.class).toInstant(),
                rs.getObject("last_seen", OffsetDateTime.class).toInstant());

        // origin and timeline are not loaded yet: nothing writes them so far
        return Alert.restore(id, snapshot, null, AlertStatus.valueOf(rs.getString("status")));
    }

    private OffsetDateTime utc(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}