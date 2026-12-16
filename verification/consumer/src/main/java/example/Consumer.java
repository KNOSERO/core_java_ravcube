package example;

import com.ravcube.jcube.lib.cache.CacheStore;
import com.ravcube.jcube.lib.event.api.EventPublisher;

final class Consumer {
    private final CacheStore cache;
    private final EventPublisher events;

    Consumer(CacheStore cache, EventPublisher events) {
        this.cache = cache;
        this.events = events;
    }
}
