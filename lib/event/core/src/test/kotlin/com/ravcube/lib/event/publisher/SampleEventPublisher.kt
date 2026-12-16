package com.ravcube.lib.event.publisher

import com.ravcube.lib.event.SampleEvent
import com.ravcube.lib.event.routing.AbstractEventPublisher
import com.ravcube.lib.event.routing.EventSource

class SampleEventPublisher : AbstractEventPublisher<SampleEvent> {
    var calls: Int = 0
        private set

    override fun source(): EventSource = EventSource.KAFKA_AFTER_COMMIT

    override fun eventType() = SampleEvent::class.java

    override fun publish(event: SampleEvent) {
        calls++
    }
}
