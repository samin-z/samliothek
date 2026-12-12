package com.samliothek.notification

import com.samliothek.lending.events.CopyCheckedOut
import com.samliothek.lending.events.CopyReturned
import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import com.samliothek.support.IntegrationTest
import com.samliothek.support.RabbitMqIntegrationTest
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test
import org.springframework.amqp.core.Message
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationEventPublisher
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.support.TransactionTemplate
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Modulith AFTER_COMMIT listener → RabbitMQ enqueue (broker via Testcontainers).
 */
@SpringBootTest
@ActiveProfiles("rabbit")
@IntegrationTest
class CheckoutNotificationRabbitFlowTest : RabbitMqIntegrationTest() {
    @Autowired
    private lateinit var events: ApplicationEventPublisher

    @Autowired
    private lateinit var transactions: TransactionTemplate

    @Autowired
    private lateinit var rabbitTemplate: RabbitTemplate

    @Value("\${samliothek.notification.queue}")
    private lateinit var queue: String

    @Test
    fun `CopyCheckedOut is enqueued on RabbitMQ after commit`() {
        val loanId = LoanId(UUID.randomUUID())
        val email = "sam+${loanId.value}@example.com"

        publishAfterCommit(
            CopyCheckedOut(
                loanId = loanId,
                memberId = MemberId(UUID.randomUUID()),
                copyId = CopyId(UUID.randomUUID()),
                dueOn = LocalDate.of(2026, 1, 29),
                recipientEmail = email,
            ),
        )

        val body = String(awaitMessage().body)
        body shouldContain loanId.value.toString()
        body shouldContain email
        body shouldContain "Loan checked out"
    }

    @Test
    fun `CopyReturned with wasOverdue is enqueued on RabbitMQ after commit`() {
        val loanId = LoanId(UUID.randomUUID())

        publishAfterCommit(
            CopyReturned(
                loanId = loanId,
                memberId = MemberId(UUID.randomUUID()),
                copyId = CopyId(UUID.randomUUID()),
                returnedAt = Instant.parse("2026-02-01T12:00:00Z"),
                wasOverdue = true,
                recipientEmail = "sam@return.example.com",
            ),
        )

        val body = String(awaitMessage().body)
        body shouldContain loanId.value.toString()
        body shouldContain "was overdue"
    }

    private fun publishAfterCommit(event: Any) {
        transactions.executeWithoutResult {
            events.publishEvent(event)
        }
    }

    private fun awaitMessage(timeoutMs: Long = 15_000): Message {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val message = rabbitTemplate.receive(queue, 500)
            if (message != null) {
                return message
            }
        }
        error("Timed out waiting for notification on $queue")
    }
}
