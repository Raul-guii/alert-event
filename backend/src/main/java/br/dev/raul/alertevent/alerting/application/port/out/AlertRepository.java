package br.dev.raul.alertevent.alerting.application.port.out;

import br.dev.raul.alertevent.alerting.domain.Alert;
import br.dev.raul.alertevent.detection.domain.Finding;
import java.util.Optional;

public interface AlertRepository {
    Optional<Alert> findUnresolved(Finding finding);
    void save(Alert alert);
}