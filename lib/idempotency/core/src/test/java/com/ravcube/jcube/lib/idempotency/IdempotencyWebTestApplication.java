package com.ravcube.jcube.lib.idempotency;

import com.ravcube.jcube.lib.cache.config.RedisConfigCache;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackageClasses = {
        IdempotencyShotController.class,
        RedisConfigCache.class
})
class IdempotencyWebTestApplication {
}
