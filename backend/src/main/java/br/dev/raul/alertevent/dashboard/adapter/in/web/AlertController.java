package br.dev.raul.alertevent.dashboard.adapter.in.web;

import br.dev.raul.alertevent.alerting.domain.AlertStatus;
import br.dev.raul.alertevent.dashboard.application.AlertQuery;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/alerts")
public class AlertController {
    private final AlertQuery query;

    public AlertController(AlertQuery query) {
        this.query = query;
    }

    @GetMapping
    public List<AlertQuery.AlertSummary> list(
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // keeps paging values within safe limits
        return query.list(status, Math.max(page, 0), Math.clamp(size, 1, 100));
    }
}