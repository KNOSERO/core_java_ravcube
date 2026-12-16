package com.ravcube.lib.idempotency;

import com.ravcube.lib.cache.config.RedisConfigCache;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackageClasses = {
        IdempotencyShotController.class,
        RedisConfigCache.class
})
class IdempotencyWebTestApplication {
}
