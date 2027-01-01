package br.dev.raul.alertevent.dashboard.application;

import br.dev.raul.alertevent.alerting.domain.AlertStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AlertQuery {

    List<AlertSummary> list(AlertStatus status, int page, int size);

    record AlertSummary(UUID id, String ruleId, String title, String severity,
                        String status, String source, String ip, String accountId,
                        long eventCount, Instant firstSeen, Instant lastSeen) {
    }
}