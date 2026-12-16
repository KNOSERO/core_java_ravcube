package com.ravcube.lib.event.outbox.repository;

import com.ravcube.lib.data.repository.GenericRepository;
import com.ravcube.lib.event.outbox.entity.OutboxEventEntity;
import java.util.UUID;

public interface OutboxEventRepository extends GenericRepository<OutboxEventEntity, UUID> {
}
