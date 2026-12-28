package br.dev.raul.alertevent.ingestion.adapter.out.persistence;

import br.dev.raul.alertevent.ingestion.application.port.out.EventRepository;
import br.dev.raul.alertevent.ingestion.domain.Event;
import br.dev.raul.alertevent.shared.domain.EventId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class EventPersistenceAdapter implements EventRepository {
    private final EventJpaRepository jpa;

    public EventPersistenceAdapter(EventJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(Event event) {
        jpa.saveAndFlush(EventJpaEntity.from(event));
    }

    @Override
    public boolean existsById(EventId id) {
        return jpa.existsById(id.value());
    }

    @Override
    public Optional<Event> findById(EventId id) {
        return jpa.findById(id.value()).map(EventJpaEntity::toDomain);
    }
}