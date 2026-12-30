package br.dev.raul.alertevent.ingestion.adapter.in.web;

import br.dev.raul.alertevent.ingestion.application.port.in.IngestEventUseCase;
import br.dev.raul.alertevent.ingestion.domain.RequestInfo;
import br.dev.raul.alertevent.shared.domain.*;
import jakarta.validation.Valid;
import java.net.InetAddress;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {
    private final IngestEventUseCase useCase;

    public EventController(IngestEventUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<Void> ingest(@Valid @RequestBody IngestEventRequest body,
                                       Authentication auth) {
        InetAddress.ofLiteral(body.actor().ip()); // rejects invalid IPs, no DNS lookup

        var request = body.request() == null ? null
                : new RequestInfo(body.request().method(), body.request().path());

        var result = useCase.ingest(new IngestEventUseCase.Command(
                new EventId(body.eventId()), body.schemaVersion(), body.type(),
                body.occurredAt(), auth.getName(), // source comes from the API key
                new Actor(body.actor().ip(), body.actor().accountId()),
                request, body.attributes()));

        var status = result == IngestEventUseCase.Result.ACCEPTED
                ? HttpStatus.ACCEPTED : HttpStatus.OK;
        return ResponseEntity.status(status).build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Void> badRequest() {
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Void> conflict() {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}
