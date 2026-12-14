package com.ravcube.lib.event

import com.ravcube.lib.event.routing.AbstractEventListener
import com.ravcube.lib.event.routing.EventSource

class OtherEventKafkaListener : AbstractEventListener<OtherEvent> {
    var calls: Int = 0
        private set

    override fun source(): EventSource = EventSource.KAFKA_AFTER_COMMIT

    override fun eventType() = OtherEvent::class.java

    override fun on(event: OtherEvent) {
        calls++
    }
}
