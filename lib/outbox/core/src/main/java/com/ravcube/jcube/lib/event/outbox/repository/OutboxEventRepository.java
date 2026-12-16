package com.ravcube.jcube.lib.event.outbox.repository;

import com.ravcube.jcube.lib.data.repository.GenericRepository;
import com.ravcube.jcube.lib.event.outbox.entity.OutboxEventEntity;
import java.util.UUID;

public interface OutboxEventRepository extends GenericRepository<OutboxEventEntity, UUID> {
}
