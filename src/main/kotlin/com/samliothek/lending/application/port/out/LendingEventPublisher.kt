package com.samliothek.lending.application.port.out

internal fun interface LendingEventPublisher {
    fun publish(event: Any)
}
