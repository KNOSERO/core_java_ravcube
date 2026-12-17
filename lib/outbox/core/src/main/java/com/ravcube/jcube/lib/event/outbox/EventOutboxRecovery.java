package com.ravcube.jcube.lib.event.outbox;

import org.springframework.scheduling.annotation.Scheduled;

final class EventOutboxRecovery {

    private final JpaEventOutboxWriter writer;
    private final long staleAfterSeconds;

    EventOutboxRecovery(JpaEventOutboxWriter writer, long staleAfterSeconds) {
        this.writer = writer;
        this.staleAfterSeconds = staleAfterSeconds;
    }

    @Scheduled(fixedDelayString = "${ravcube.event.outbox.recovery-interval-ms:30000}")
    void recover() {
        writer.recoverAbandoned(100, staleAfterSeconds);
    }
}
