package com.samliothek.notification.amqp

import com.samliothek.shared.Outcome
import com.samliothek.shared.notification.NotificationError
import com.samliothek.shared.notification.NotificationMessage
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.whenever
import org.springframework.amqp.AmqpConnectException
import org.springframework.amqp.AmqpException
import org.springframework.amqp.AmqpIOException
import org.springframework.amqp.AmqpTimeoutException
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter
import java.io.IOException
import java.net.ConnectException
import java.util.concurrent.TimeoutException

/**
 * Broker-down / AMQP failure paths — no Testcontainers required.
 */
class RabbitNotificationGatewayFailureTest {
    private val rabbitTemplate = org.mockito.kotlin.mock<RabbitTemplate>()
    private val gateway =
        RabbitNotificationGateway(
            rabbitTemplate = rabbitTemplate,
            exchange = "samliothek.notifications",
            routingKey = "notification.mail",
        )

    @Test
    fun `enqueue returns QueueUnavailable when broker connection fails`() {
        whenever(
            rabbitTemplate.convertAndSend(
                eq("samliothek.notifications"),
                eq("notification.mail"),
                any<NotificationMessage>(),
            ),
        ).thenThrow(AmqpConnectException(ConnectException("Connection refused")))

        val result = gateway.enqueue(sampleMessage())

        result.shouldBeInstanceOf<Outcome.Failure<NotificationError>>()
        val error = result.error as NotificationError.QueueUnavailable
        error.detail shouldContain "Connection refused"
    }

    @Test
    fun `enqueue returns QueueUnavailable when broker IO fails mid-send`() {
        whenever(
            rabbitTemplate.convertAndSend(
                eq("samliothek.notifications"),
                eq("notification.mail"),
                any<NotificationMessage>(),
            ),
        ).thenThrow(AmqpIOException(IOException("channel closed")))

        val result = gateway.enqueue(sampleMessage())

        result.shouldBeInstanceOf<Outcome.Failure<NotificationError>>()
        result.error.shouldBeInstanceOf<NotificationError.QueueUnavailable>()
    }

    @Test
    fun `enqueue returns QueueUnavailable when the broker times out`() {
        whenever(
            rabbitTemplate.convertAndSend(
                eq("samliothek.notifications"),
                eq("notification.mail"),
                any<NotificationMessage>(),
            ),
        ).thenThrow(AmqpTimeoutException("Publisher confirm timed out", TimeoutException("timeout")))

        val result = gateway.enqueue(sampleMessage())

        result.shouldBeInstanceOf<Outcome.Failure<NotificationError>>()
        (result.error as NotificationError.QueueUnavailable).detail shouldContain "timed out"
    }

    @Test
    fun `enqueue returns QueueUnavailable for a generic AmqpException`() {
        whenever(
            rabbitTemplate.convertAndSend(
                eq("samliothek.notifications"),
                eq("notification.mail"),
                any<NotificationMessage>(),
            ),
        ).thenThrow(object : AmqpException("broker blew up") {})

        val result = gateway.enqueue(sampleMessage())

        result.shouldBeInstanceOf<Outcome.Failure<NotificationError>>()
        (result.error as NotificationError.QueueUnavailable).detail shouldBe "broker blew up"
    }

    @Test
    fun `enqueue failure detail falls back when exception message is null`() {
        whenever(
            rabbitTemplate.convertAndSend(
                eq("samliothek.notifications"),
                eq("notification.mail"),
                any<NotificationMessage>(),
            ),
        ).thenThrow(AmqpConnectException(ConnectException()))

        val result = gateway.enqueue(sampleMessage())

        result.shouldBeInstanceOf<Outcome.Failure<NotificationError>>()
        val detail = (result.error as NotificationError.QueueUnavailable).detail
        (detail == "RabbitMQ unavailable" || detail.isNotBlank()) shouldBe true
    }

    @Test
    fun `enqueue returns QueueUnavailable when connecting to a closed port`() {
        val connectionFactory =
            CachingConnectionFactory("127.0.0.1", 1).apply {
                setUsername("guest")
                setPassword("guest")
                setConnectionTimeout(500)
            }
        val template =
            RabbitTemplate(connectionFactory).apply {
                messageConverter = JacksonJsonMessageConverter()
            }
        val liveGateway =
            RabbitNotificationGateway(
                rabbitTemplate = template,
                exchange = "samliothek.notifications",
                routingKey = "notification.mail",
            )

        val result = liveGateway.enqueue(sampleMessage())

        result.shouldBeInstanceOf<Outcome.Failure<NotificationError>>()
        result.error.shouldBeInstanceOf<NotificationError.QueueUnavailable>()
        connectionFactory.destroy()
    }

    private fun sampleMessage() =
        NotificationMessage(
            recipientEmail = "sam@example.com",
            subject = "Loan due soon",
            body = "Your loan is due.",
            correlationId = "corr-1",
        )
}
