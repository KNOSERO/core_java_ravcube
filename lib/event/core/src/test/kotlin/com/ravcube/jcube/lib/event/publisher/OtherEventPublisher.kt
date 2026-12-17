package com.ravcube.jcube.lib.event.publisher

import com.ravcube.jcube.lib.event.OtherEvent
import com.ravcube.jcube.lib.event.routing.AbstractEventPublisher
import com.ravcube.jcube.lib.event.routing.EventSource

class OtherEventPublisher : AbstractEventPublisher<OtherEvent> {
    var calls: Int = 0
        private set

    override fun source(): EventSource = EventSource.SPRING_AFTER_ROLLBACK

    override fun eventType() = OtherEvent::class.java

    override fun publish(event: OtherEvent) {
        calls++
    }
}
