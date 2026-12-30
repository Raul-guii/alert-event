package br.dev.raul.alertevent.ingestion.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface EventJpaRepository extends JpaRepository<EventJpaEntity, UUID> {
    List<EventJpaEntity> findBySourceAndActorIpAndOccurredAtBetween(
            String source, String actorIp, Instant from, Instant to);
}
