package com.samliothek.notification.amqp

import com.samliothek.shared.notification.NotificationMessage
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Profile
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Component

/**
 * Reads queued notification messages and sends real email via SMTP.
 * Enable with `samliothek.notification.mail.enabled=true` and spring.mail.* credentials.
 */
@Component
@Profile("rabbit")
@ConditionalOnProperty(prefix = "samliothek.notification.mail", name = ["enabled"], havingValue = "true")
internal class MailNotificationConsumer(
    private val mailSender: JavaMailSender,
    @Value("\${samliothek.notification.mail.from}") private val from: String,
    @Value("\${samliothek.notification.mail.to-override:}") private val toOverride: String,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @RabbitListener(queues = ["\${samliothek.notification.queue}"])
    fun onMessage(message: NotificationMessage) {
        val to = toOverride.ifBlank { message.recipientEmail }
        val mail =
            SimpleMailMessage().apply {
                setFrom(from)
                setTo(to)
                subject = message.subject
                text = message.body + "\n\ncorrelationId=" + message.correlationId
            }
        mailSender.send(mail)
        log.info(
            "notification email sent to={} subject={} correlationId={}",
            to,
            message.subject,
            message.correlationId,
        )
    }
}
