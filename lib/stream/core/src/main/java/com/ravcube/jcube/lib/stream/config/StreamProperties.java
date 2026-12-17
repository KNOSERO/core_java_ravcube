package com.ravcube.jcube.lib.stream.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Objects;

@Component
@ConfigurationProperties(prefix = "ravcube.stream")
public final class StreamProperties {

    private Duration timeout = Duration.ofMinutes(30);
    private int maxIdsPerSubscription = 100;
    private int maxSubscriptions = 1_000;

    public Duration timeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        Objects.requireNonNull(timeout, "timeout must not be null");
        if (timeout.isNegative() || timeout.isZero()) {
            throw new IllegalArgumentException("timeout must be greater than zero");
        }
        this.timeout = timeout;
    }

    public int maxIdsPerSubscription() {
        return maxIdsPerSubscription;
    }

    public void setMaxIdsPerSubscription(int maxIdsPerSubscription) {
        this.maxIdsPerSubscription = requirePositive(maxIdsPerSubscription, "maxIdsPerSubscription");
    }

    public int maxSubscriptions() {
        return maxSubscriptions;
    }

    public void setMaxSubscriptions(int maxSubscriptions) {
        this.maxSubscriptions = requirePositive(maxSubscriptions, "maxSubscriptions");
    }

    private static int requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be greater than zero");
        }
        return value;
    }
}
