package br.dev.raul.alertevent.alerting.application.service;

import br.dev.raul.alertevent.alerting.application.port.out.AlertRepository;
import br.dev.raul.alertevent.alerting.domain.Alert;
import br.dev.raul.alertevent.detection.domain.Finding;
import java.time.Duration;
import org.springframework.stereotype.Service;

@Service
public class AlertService {
    private static final Duration WINDOW = Duration.ofMinutes(5);
    private final AlertRepository alerts;

    public AlertService(AlertRepository alerts) {
        this.alerts = alerts;
    }

    public void handle(Finding finding) {
        alerts.findUnresolved(finding)
                .filter(a -> !finding.firstSeen().isAfter(a.lastSeen().plus(WINDOW)))
                .ifPresentOrElse(alert -> {
                    alert.add(finding);
                    alerts.save(alert);
                }, () -> alerts.save(Alert.open(finding, null)));
    }
}