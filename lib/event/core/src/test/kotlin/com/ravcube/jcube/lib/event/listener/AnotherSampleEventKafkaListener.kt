package com.ravcube.jcube.lib.event

import com.ravcube.jcube.lib.event.routing.AbstractEventListener
import com.ravcube.jcube.lib.event.routing.EventSource

class AnotherSampleEventKafkaListener : AbstractEventListener<SampleEvent> {
    var calls: Int = 0
        private set

    override fun source(): EventSource = EventSource.KAFKA_AFTER_COMMIT

    override fun eventType() = SampleEvent::class.java

    override fun on(event: SampleEvent) {
        calls++
    }
}
