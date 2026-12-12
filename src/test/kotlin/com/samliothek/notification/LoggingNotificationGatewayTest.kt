package com.samliothek.notification

import com.samliothek.shared.Outcome
import com.samliothek.shared.notification.NotificationMessage
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.jupiter.api.Test

class LoggingNotificationGatewayTest {
    @Test
    fun `enqueue always succeeds for the local stub`() {
        val gateway = LoggingNotificationGateway()

        val result =
            gateway.enqueue(
                NotificationMessage(
                    recipientEmail = "sam@example.com",
                    subject = "hello",
                    body = "body",
                    correlationId = "corr-1",
                ),
            )

        result.shouldBeInstanceOf<Outcome.Success<Unit>>()
    }
}
