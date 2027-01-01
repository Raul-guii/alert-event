package br.dev.raul.alertevent.dashboard.adapter.out.query;

import br.dev.raul.alertevent.alerting.domain.AlertStatus;
import br.dev.raul.alertevent.dashboard.application.AlertQuery;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AlertQueryAdapter implements AlertQuery {
    private final JdbcClient jdbc;

    public AlertQueryAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<AlertSummary> list(AlertStatus status, int page, int size) {
        return jdbc.sql("""
                        SELECT a.*, (SELECT count(*) FROM alert_evidence e
                                     WHERE e.alert_id = a.id) AS event_count
                        FROM alerts a
                        WHERE CAST(:status AS VARCHAR) IS NULL OR a.status = :status
                        ORDER BY a.last_seen DESC, a.id
                        LIMIT :size OFFSET :offset
                        """)
                .param("status", status == null ? null : status.name(), Types.VARCHAR)
                .param("size", size)
                .param("offset", (long) page * size)
                .query((rs, row) -> new AlertSummary(
                        rs.getObject("id", UUID.class), rs.getString("rule_id"),
                        rs.getString("title"), rs.getString("severity"),
                        rs.getString("status"), rs.getString("source"),
                        rs.getString("actor_ip"), rs.getString("actor_account_id"),
                        rs.getLong("event_count"),
                        rs.getObject("first_seen", OffsetDateTime.class).toInstant(),
                        rs.getObject("last_seen", OffsetDateTime.class).toInstant()))
                .list();
    }
}