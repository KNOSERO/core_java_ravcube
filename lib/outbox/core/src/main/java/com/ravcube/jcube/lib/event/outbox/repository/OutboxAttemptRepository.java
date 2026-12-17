package com.ravcube.jcube.lib.event.outbox.repository;

import com.ravcube.jcube.lib.data.repository.GenericRepository;
import com.ravcube.jcube.lib.event.outbox.entity.OutboxAttemptEntity;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.Query;

public interface OutboxAttemptRepository extends GenericRepository<OutboxAttemptEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select attempt from OutboxAttemptEntity attempt where attempt.id = :id")
    Optional<OutboxAttemptEntity> findLockedById(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "-2"))
    List<OutboxAttemptEntity> findTop100ByStatusAndCreatedAtBeforeOrderByCreatedAtAsc(
            OutboxAttemptEntity.Status status, Instant cutoff, Pageable pageable);
}
