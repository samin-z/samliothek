package com.samliothek.notification

import com.samliothek.lending.events.CopyCheckedOut
import com.samliothek.lending.events.CopyReturned
import com.samliothek.shared.Outcome
import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import com.samliothek.shared.notification.NotificationError
import com.samliothek.shared.notification.NotificationGateway
import com.samliothek.shared.notification.NotificationMessage
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList

class LoanNotificationListenerTest {
    private val loanId = LoanId(UUID.fromString("11111111-1111-1111-1111-111111111111"))
    private val memberId = MemberId(UUID.fromString("22222222-2222-2222-2222-222222222222"))
    private val copyId = CopyId(UUID.fromString("33333333-3333-3333-3333-333333333333"))

    @Test
    fun `checked out event is enqueued with due date in the body`() {
        val gateway = RecordingGateway()
        val listener = LoanNotificationListener(gateway)

        listener.onCheckedOut(
            CopyCheckedOut(
                loanId = loanId,
                memberId = memberId,
                copyId = copyId,
                dueOn = LocalDate.of(2026, 1, 29),
                recipientEmail = "sam@example.com",
            ),
        )

        val message = gateway.messages.single()
        message.recipientEmail shouldBe "sam@example.com"
        message.subject shouldBe "Loan checked out"
        message.body shouldContain "2026-01-29"
        message.correlationId shouldBe loanId.value.toString()
    }

    @Test
    fun `returned overdue event marks subject`() {
        val gateway = RecordingGateway()
        val listener = LoanNotificationListener(gateway)

        listener.onReturned(
            CopyReturned(
                loanId = loanId,
                memberId = memberId,
                copyId = copyId,
                returnedAt = Instant.parse("2026-02-01T12:00:00Z"),
                wasOverdue = true,
                recipientEmail = "sam@example.com",
            ),
        )

        gateway.messages.single().subject shouldBe "Loan returned (was overdue)"
    }

    @Test
    fun `queue failure is thrown so Modulith can retry the publication`() {
        val gateway =
            NotificationGateway {
                Outcome.Failure(NotificationError.QueueUnavailable("broker down"))
            }
        val listener = LoanNotificationListener(gateway)

        shouldThrow<NotificationEnqueueFailed> {
            listener.onCheckedOut(
                CopyCheckedOut(
                    loanId = loanId,
                    memberId = memberId,
                    copyId = copyId,
                    dueOn = LocalDate.of(2026, 1, 29),
                    recipientEmail = "sam@example.com",
                ),
            )
        }
    }

    private class RecordingGateway : NotificationGateway {
        val messages = CopyOnWriteArrayList<NotificationMessage>()

        override fun enqueue(message: NotificationMessage): Outcome<NotificationError, Unit> {
            messages += message
            return Outcome.Success(Unit)
        }
    }
}
