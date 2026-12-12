package com.samliothek.notification.amqp

import com.samliothek.shared.Outcome
import com.samliothek.shared.notification.NotificationMessage
import com.samliothek.support.IntegrationTest
import com.samliothek.support.RabbitMqIntegrationTest
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.jupiter.api.Test
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * RabbitMQ adapter tests against a real broker (Testcontainers).
 */
@SpringBootTest
@ActiveProfiles("rabbit")
@IntegrationTest
class RabbitNotificationGatewayTest : RabbitMqIntegrationTest() {
    @Autowired
    private lateinit var gateway: RabbitNotificationGateway

    @Autowired
    private lateinit var rabbitTemplate: RabbitTemplate

    @Value("\${samliothek.notification.queue}")
    private lateinit var queue: String

    @Test
    fun `enqueue publishes a message that can be consumed from the queue`() {
        val correlationId = UUID.randomUUID().toString()
        val message =
            NotificationMessage(
                recipientEmail = "sam@example.com",
                subject = "Loan due soon",
                body = "Your loan is due.",
                correlationId = correlationId,
            )

        gateway.enqueue(message).shouldBeInstanceOf<Outcome.Success<Unit>>()

        val received = rabbitTemplate.receive(queue, TimeUnit.SECONDS.toMillis(5))
        received shouldNotBe null
        String(received!!.body) shouldContain correlationId
        String(received.body) shouldContain "sam@example.com"
    }

    @Test
    fun `enqueue succeeds for multiple messages`() {
        repeat(3) { i ->
            gateway
                .enqueue(
                    NotificationMessage(
                        recipientEmail = "user$i@example.com",
                        subject = "Subject $i",
                        body = "Body $i",
                        correlationId = "corr-$i",
                    ),
                ).shouldBeInstanceOf<Outcome.Success<Unit>>()
        }

        repeat(3) {
            rabbitTemplate.receive(queue, TimeUnit.SECONDS.toMillis(5)) shouldNotBe null
        }
    }
}
