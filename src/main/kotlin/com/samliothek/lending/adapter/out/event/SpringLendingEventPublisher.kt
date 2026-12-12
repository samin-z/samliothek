package com.samliothek.lending.adapter.out.event

import com.samliothek.lending.application.port.out.LendingEventPublisher
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component

/**
 * Publishes inside the caller's transaction on purpose.
 * Modulith records the event in `event_publication` with the loan/copy writes;
 * listeners (`@ApplicationModuleListener`) run AFTER_COMMIT asynchronously.
 */
@Component
internal class SpringLendingEventPublisher(
    private val publisher: ApplicationEventPublisher,
) : LendingEventPublisher {
    override fun publish(event: Any) {
        publisher.publishEvent(event)
    }
}
