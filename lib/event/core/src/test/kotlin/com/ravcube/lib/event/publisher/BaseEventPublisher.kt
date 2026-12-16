package com.ravcube.lib.event.publisher

import com.ravcube.lib.event.BaseEvent
import com.ravcube.lib.event.routing.AbstractEventPublisher
import com.ravcube.lib.event.routing.EventSource

class BaseEventPublisher : AbstractEventPublisher<BaseEvent> {
    var calls: Int = 0
        private set

    override fun source(): EventSource = EventSource.KAFKA_AFTER_COMMIT

    override fun eventType() = BaseEvent::class.java

    override fun publish(event: BaseEvent) {
        calls++
    }
}
