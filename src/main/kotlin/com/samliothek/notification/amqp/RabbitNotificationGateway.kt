package com.samliothek.notification.amqp

import com.samliothek.shared.Outcome
import com.samliothek.shared.Outcome.Failure
import com.samliothek.shared.Outcome.Success
import com.samliothek.shared.notification.NotificationError
import com.samliothek.shared.notification.NotificationGateway
import com.samliothek.shared.notification.NotificationMessage
import org.slf4j.LoggerFactory
import org.springframework.amqp.AmqpException
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

/**
 * External queue adapter. Checkout never waits on this — Modulith retries the listener
 * if enqueue fails after the loan has already committed.
 */
@Component
@Profile("rabbit")
internal class RabbitNotificationGateway(
    private val rabbitTemplate: RabbitTemplate,
    @Value("\${samliothek.notification.exchange}") private val exchange: String,
    @Value("\${samliothek.notification.routing-key}") private val routingKey: String,
) : NotificationGateway {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun enqueue(message: NotificationMessage): Outcome<NotificationError, Unit> =
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, message)
            Success(Unit)
        } catch (ex: AmqpException) {
            log.warn(
                "notification enqueue failed correlationId={}: {}",
                message.correlationId,
                ex.message,
            )
            Failure(NotificationError.QueueUnavailable(ex.message ?: "RabbitMQ unavailable"))
        }
}
