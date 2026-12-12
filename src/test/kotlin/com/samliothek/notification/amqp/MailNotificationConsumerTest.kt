package com.samliothek.notification.amqp

import com.samliothek.shared.notification.NotificationMessage
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender

class MailNotificationConsumerTest {
    @Test
    fun `sends to override address when configured`() {
        val mailSender = mock<JavaMailSender>()
        val consumer =
            MailNotificationConsumer(
                mailSender = mailSender,
                from = "noreply@samliothek.local",
                toOverride = "demo@samliothek.local",
            )

        consumer.onMessage(
            NotificationMessage(
                recipientEmail = "someone-else@example.com",
                subject = "Loan checked out",
                body = "due soon",
                correlationId = "corr-1",
            ),
        )

        val captor = argumentCaptor<SimpleMailMessage>()
        verify(mailSender).send(captor.capture())
        captor.firstValue.to!![0] shouldBe "demo@samliothek.local"
        captor.firstValue.subject shouldBe "Loan checked out"
    }

    @Test
    fun `sends to message recipient when override is blank`() {
        val mailSender = mock<JavaMailSender>()
        val consumer =
            MailNotificationConsumer(
                mailSender = mailSender,
                from = "noreply@example.com",
                toOverride = "",
            )

        consumer.onMessage(
            NotificationMessage(
                recipientEmail = "member@example.com",
                subject = "Loan returned",
                body = "thanks",
                correlationId = "corr-2",
            ),
        )

        val captor = argumentCaptor<SimpleMailMessage>()
        verify(mailSender).send(captor.capture())
        captor.firstValue.to!![0] shouldBe "member@example.com"
    }
}
