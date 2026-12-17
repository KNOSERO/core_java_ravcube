package com.ravcube.jcube.lib.idempotency;

import com.ravcube.jcube.lib.cache.CacheStore;
import io.github.josipmusa.idempotency.core.AcquireResult;
import io.github.josipmusa.idempotency.core.IdempotencyContext;
import io.github.josipmusa.idempotency.core.IdempotencyStore;
import io.github.josipmusa.idempotency.core.StoredResponse;
import io.github.josipmusa.idempotency.core.exception.IdempotencyLeaseLostException;
import java.time.Clock;
import java.time.Duration;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import java.util.function.UnaryOperator;

public class CacheStoreIdempotencyStore implements IdempotencyStore {

    private static final Duration FAILED_ENTRY_TTL = Duration.ofMinutes(1);
    private static final long POLL_NANOS = TimeUnit.MILLISECONDS.toNanos(20);

    private final Clock clock;
    private final IdempotencyCacheKeyFactory cacheKeyFactory;
    private final IdempotencyEntryRepository entries;

    public CacheStoreIdempotencyStore(CacheStore cacheStore, String keyPrefix) {
        this(cacheStore, Clock.systemUTC(), keyPrefix);
    }

    CacheStoreIdempotencyStore(CacheStore cacheStore, Clock clock, String keyPrefix) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
        this.cacheKeyFactory = new IdempotencyCacheKeyFactory(keyPrefix);
        this.entries = new IdempotencyEntryRepository(cacheStore);
    }

    @Override
    public AcquireResult tryAcquire(IdempotencyContext context) {
        Objects.requireNonNull(context, "context must not be null");
        IdempotencyCacheKey key = cacheKeyFactory.from(context.key());
        String leaseId = UUID.randomUUID().toString();
        long started = System.nanoTime();
        long timeout = context.lockTimeout().toNanos();

        do {
            IdempotencyEntry current = entries.find(key).orElse(null);
            if (current != null && current.isComplete()) {
                return current.hasSameFingerprint(context)
                        ? AcquireResult.duplicate(current.toStoredResponse())
                        : AcquireResult.fingerprintMismatch(current.requestFingerprint(), context.requestFingerprint());
            }

            var now = clock.instant();
            IdempotencyEntry next = IdempotencyEntry.inProgress(context, now, leaseId);
            boolean acquired = current == null
                    ? entries.putIfAbsent(key, next, context.ttl())
                    : current.canBeAcquired(now) && entries.replace(key, current, next, context.ttl());
            if (acquired) {
                return AcquireResult.acquired(leaseId);
            }

            long remaining = timeout - (System.nanoTime() - started);
            if (remaining <= 0 || Thread.currentThread().isInterrupted()) {
                break;
            }
            LockSupport.parkNanos(Math.min(POLL_NANOS, remaining));
        } while (System.nanoTime() - started < timeout);
        return AcquireResult.lockTimeout(context.key());
    }

    @Override
    public void complete(String key, String leaseId, StoredResponse response, Duration ttl) {
        Objects.requireNonNull(response, "response must not be null");
        update(key, leaseId, Objects.requireNonNull(ttl, "ttl must not be null"),
                entry -> entry.complete(response), false);
    }

    @Override
    public void release(String key, String leaseId) {
        update(key, leaseId, FAILED_ENTRY_TTL, entry -> entry.failed(FAILED_ENTRY_TTL), false);
    }

    @Override
    public void extendLock(String key, String leaseId, Duration extension) {
        Objects.requireNonNull(extension, "extension must not be null");
        update(key, leaseId, null, entry -> entry.extendLock(clock.instant(), extension), true);
    }

    @Override
    public int purgeExpired() {
        return 0;
    }

    private void update(String key, String leaseId, Duration ttl,
                        UnaryOperator<IdempotencyEntry> change, boolean ignoreLostLease) {
        IdempotencyCacheKey cacheKey = cacheKeyFactory.from(key);
        Objects.requireNonNull(leaseId, "leaseId must not be null");
        for (int attempt = 0; attempt < 16; attempt++) {
            IdempotencyEntry current = entries.find(cacheKey).orElse(null);
            if (current == null || !current.isInProgress() || !leaseId.equals(current.leaseId())) {
                if (ignoreLostLease) {
                    return;
                }
                throw new IdempotencyLeaseLostException("Idempotency lease lost for key " + key);
            }
            if (entries.replace(cacheKey, current, change.apply(current), ttl == null ? current.ttl() : ttl)) {
                return;
            }
        }
        if (!ignoreLostLease) {
            throw new IdempotencyLeaseLostException("Could not update idempotency lease for key " + key);
        }
    }
}
