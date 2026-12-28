package br.dev.raul.alertevent.ingestion.adapter.out.persistence;

import br.dev.raul.alertevent.ingestion.domain.*;
import br.dev.raul.alertevent.shared.domain.*;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "events")
public class EventJpaEntity implements Persistable<UUID> {

    @Transient
    private boolean isNew = true;

    @Override
    public UUID getId() { return id; }

    @Override
    public boolean isNew() { return isNew; }

    @PostLoad
    @PostPersist
    void markNotNew() { isNew = false; }

    @Id
    private UUID id;
    @Column(name = "schema_version")
    private short schemaVersion;
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type")
    private EventType type;
    @Column(name = "occurred_at")
    private Instant occurredAt;
    @Column(name = "received_at")
    private Instant receivedAt;
    private String source;
    @Column(name = "actor_ip")
    private String actorIp;
    @Column(name = "actor_account_id")
    private String actorAccountId;
    @Column(name = "request_method")
    private String requestMethod;
    @Column(name = "request_path")
    private String requestPath;
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> attributes;

    protected EventJpaEntity() {} // required by JPA

    public static EventJpaEntity from(Event event) {
        var entity = new EventJpaEntity();
        entity.id = event.id().value();
        entity.schemaVersion = (short) event.schemaVersion();
        entity.type = event.type();
        entity.occurredAt = event.occurredAt();
        entity.receivedAt = event.receivedAt();
        entity.source = event.source();
        entity.actorIp = event.actor().ip();
        entity.actorAccountId = event.actor().accountId();
        if (event.request() != null) {
            entity.requestMethod = event.request().method();
            entity.requestPath = event.request().path();
        }
        entity.attributes = event.attributes();
        return entity;
    }

    public Event toDomain() {
        var request = requestMethod == null ? null : new RequestInfo(requestMethod, requestPath);
        return new Event(new EventId(id), schemaVersion, type, occurredAt, receivedAt,
                source, new Actor(actorIp, actorAccountId), request, attributes);
    }
}