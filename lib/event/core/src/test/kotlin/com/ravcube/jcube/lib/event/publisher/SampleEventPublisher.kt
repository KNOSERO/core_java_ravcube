package com.ravcube.jcube.lib.event.publisher

import com.ravcube.jcube.lib.event.SampleEvent
import com.ravcube.jcube.lib.event.routing.AbstractEventPublisher
import com.ravcube.jcube.lib.event.routing.EventSource

class SampleEventPublisher : AbstractEventPublisher<SampleEvent> {
    var calls: Int = 0
        private set

    override fun source(): EventSource = EventSource.KAFKA_AFTER_COMMIT

    override fun eventType() = SampleEvent::class.java

    override fun publish(event: SampleEvent) {
        calls++
    }
}
