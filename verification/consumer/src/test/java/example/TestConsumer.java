package example;

import com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles;
import com.ravcube.jcube.test.redis.RedisTestProfiles;

final class TestConsumer {
    static final String[] PROFILES = {
            "redis", RedisTestProfiles.TEST_REDIS_PROFILE,
            PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE
    };
}
