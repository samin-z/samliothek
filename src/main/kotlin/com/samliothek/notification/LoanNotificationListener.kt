package com.samliothek.notification

import com.samliothek.lending.events.CopyCheckedOut
import com.samliothek.lending.events.CopyReturned
import com.samliothek.shared.Outcome
import com.samliothek.shared.notification.NotificationError
import com.samliothek.shared.notification.NotificationGateway
import com.samliothek.shared.notification.NotificationMessage
import org.springframework.modulith.events.ApplicationModuleListener
import org.springframework.stereotype.Component

/**
 * Maps lending events to [NotificationMessage]s and enqueues them.
 * Throws on [NotificationError.QueueUnavailable] so Modulith leaves the
 * publication incomplete and retries — the loan itself is already committed.
 */
@Component
internal class LoanNotificationListener(
    private val gateway: NotificationGateway,
) {
    @ApplicationModuleListener
    fun onCheckedOut(event: CopyCheckedOut) {
        enqueueOrRetry(
            NotificationMessage(
                recipientEmail = event.recipientEmail,
                subject = "Loan checked out",
                body = "Your loan ${event.loanId.value} is due on ${event.dueOn}.",
                correlationId = event.loanId.value.toString(),
            ),
        )
    }

    @ApplicationModuleListener
    fun onReturned(event: CopyReturned) {
        val overdueNote = if (event.wasOverdue) " (was overdue)" else ""
        enqueueOrRetry(
            NotificationMessage(
                recipientEmail = event.recipientEmail,
                subject = "Loan returned$overdueNote",
                body = "Your loan ${event.loanId.value} was returned at ${event.returnedAt}.",
                correlationId = event.loanId.value.toString(),
            ),
        )
    }

    private fun enqueueOrRetry(message: NotificationMessage) {
        when (val result = gateway.enqueue(message)) {
            is Outcome.Success -> Unit
            is Outcome.Failure -> throw NotificationEnqueueFailed(result.error)
        }
    }
}

internal class NotificationEnqueueFailed(
    val error: NotificationError,
) : RuntimeException("notification enqueue failed: $error")
