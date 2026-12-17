package com.ravcube.jcube.lib.stream.sse;

import com.ravcube.jcube.lib.stream.common.StreamCapacityExceededException;
import com.ravcube.jcube.lib.stream.config.StreamProperties;
import com.ravcube.jcube.lib.stream.domain.Refresh;
import com.ravcube.jcube.lib.stream.domain.Subscription;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.Semaphore;
import java.util.function.LongFunction;

@Component
public final class StreamRegistry implements DisposableBean {

    public static final String REFRESH_EVENT = "refresh";

    private final Duration timeout;
    private final int maxIdsPerSubscription;
    private final Semaphore capacity;
    private final LongFunction<SseEmitter> emitterFactory;
    private final Executor sender;
    private final ExecutorService ownedSender;
    private final ConcurrentHashMap<SseEmitter, Subscription> subscriptions = new ConcurrentHashMap<>();

    @Autowired
    public StreamRegistry(StreamProperties properties) {
        this(properties, SseEmitter::new, Executors.newVirtualThreadPerTaskExecutor());
    }

    StreamRegistry(
            StreamProperties properties,
            LongFunction<SseEmitter> emitterFactory
    ) {
        this(properties, emitterFactory, Runnable::run, null);
    }

    private StreamRegistry(
            StreamProperties properties,
            LongFunction<SseEmitter> emitterFactory,
            ExecutorService sender
    ) {
        this(properties, emitterFactory, sender, sender);
    }

    private StreamRegistry(
            StreamProperties properties,
            LongFunction<SseEmitter> emitterFactory,
            Executor sender,
            ExecutorService ownedSender
    ) {
        StreamProperties config = Objects.requireNonNull(properties, "properties must not be null");
        this.timeout = config.timeout();
        this.maxIdsPerSubscription = config.maxIdsPerSubscription();
        this.capacity = new Semaphore(config.maxSubscriptions());
        this.emitterFactory = Objects.requireNonNull(emitterFactory, "emitterFactory must not be null");
        this.sender = Objects.requireNonNull(sender, "sender must not be null");
        this.ownedSender = ownedSender;
    }

    public SseEmitter subscribe(String resourceName, Collection<String> resourceIds) {
        Subscription subscription = Subscription.create(
                resourceName,
                Objects.requireNonNull(resourceIds, "resourceIds must not be null"),
                maxIdsPerSubscription
        );
        if (!capacity.tryAcquire()) {
            throw new StreamCapacityExceededException(
                    "Maximum number of stream subscriptions has been reached"
            );
        }

        final SseEmitter emitter;
        try {
            emitter = Objects.requireNonNull(
                    emitterFactory.apply(timeout.toMillis()),
                    "emitterFactory returned null"
            );
        } catch (RuntimeException | Error exception) {
            capacity.release();
            throw exception;
        }

        if (subscriptions.putIfAbsent(emitter, subscription) != null) {
            capacity.release();
            throw new IllegalStateException("emitterFactory returned an active emitter");
        }

        try {
            emitter.onCompletion(() -> remove(emitter));
            emitter.onTimeout(() -> {
                remove(emitter);
                emitter.complete();
            });
            emitter.onError(error -> remove(emitter));
        } catch (RuntimeException | Error exception) {
            remove(emitter);
            throw exception;
        }
        try {
            emitter.send(SseEmitter.event().comment("connected"));
        } catch (IOException exception) {
            remove(emitter);
            throw new IllegalStateException("Could not initialize stream", exception);
        }
        return emitter;
    }

    public void publish(Refresh message) {
        Objects.requireNonNull(message, "message must not be null");
        RefreshNotification notification = new RefreshNotification(
                message.getResourceId(),
                message.getVersion()
        );
        subscriptions.forEach((emitter, subscription) -> {
            if (subscription.accepts(message.getResourceName(), notification.resourceId())) {
                scheduleSend(emitter, notification);
            }
        });
    }

    private void scheduleSend(SseEmitter emitter, RefreshNotification notification) {
        try {
            sender.execute(() -> send(emitter, notification));
        } catch (RejectedExecutionException exception) {
            remove(emitter);
            emitter.completeWithError(exception);
        }
    }

    private void send(SseEmitter emitter, RefreshNotification notification) {
        if (!subscriptions.containsKey(emitter)) {
            return;
        }

        try {
            emitter.send(
                    SseEmitter.event()
                            .name(REFRESH_EVENT)
                            .data(notification)
            );
        } catch (IOException | IllegalStateException exception) {
            remove(emitter);
            emitter.completeWithError(exception);
        }
    }

    private void remove(SseEmitter emitter) {
        if (subscriptions.remove(emitter) != null) capacity.release();
    }

    @Override
    public void destroy() {
        List<SseEmitter> active = List.copyOf(subscriptions.keySet());
        subscriptions.clear();
        active.forEach(emitter -> {
            try {
                emitter.complete();
            } catch (IllegalStateException ignored) {
                // The client may have disconnected while the server was shutting down.
            }
        });
        if (ownedSender != null) {
            ownedSender.shutdownNow();
        }
    }

    record RefreshNotification(String resourceId, long version) { }
}
