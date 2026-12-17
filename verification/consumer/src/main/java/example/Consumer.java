package example;

import com.ravcube.jcube.lib.cache.CacheStore;
import com.ravcube.jcube.lib.cache.config.CacheApiConfiguration;
import com.ravcube.jcube.lib.event.api.EventPublisher;
import com.ravcube.jcube.lib.search.config.SearchApiConfiguration;
import com.ravcube.jcube.lib.security.config.SecurityApiConfiguration;

final class Consumer {
    static final Class<?>[] CONFIGURATIONS = {
            CacheApiConfiguration.class, SearchApiConfiguration.class, SecurityApiConfiguration.class
    };
    private final CacheStore cache;
    private final EventPublisher events;

    Consumer(CacheStore cache, EventPublisher events) {
        this.cache = cache;
        this.events = events;
    }
}
