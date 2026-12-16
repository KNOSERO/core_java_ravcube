package com.ravcube.lib.event

import com.ravcube.lib.event.routing.AbstractEventListener
import com.ravcube.lib.event.routing.EventSource

class BaseEventKafkaListener : AbstractEventListener<BaseEvent> {
    var calls: Int = 0
        private set

    override fun source(): EventSource = EventSource.KAFKA_AFTER_COMMIT

    override fun eventType() = BaseEvent::class.java

    override fun on(event: BaseEvent) {
        calls++
    }
}
