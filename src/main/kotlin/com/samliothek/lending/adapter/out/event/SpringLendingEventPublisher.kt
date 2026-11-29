package com.samliothek.lending.adapter.out.event

import com.samliothek.lending.application.port.out.LendingEventPublisher
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component

@Component
internal class SpringLendingEventPublisher(
    private val publisher: ApplicationEventPublisher,
) : LendingEventPublisher {
    override fun publish(event: Any) {
        publisher.publishEvent(event)
    }
}
