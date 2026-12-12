package com.samliothek.support

import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.rabbitmq.RabbitMQContainer

/**
 * Shared RabbitMQ Testcontainers wiring for notification adapter tests.
 *
 * The broker is a JVM singleton (not `@Container` per class) so Spring contexts
 * don't keep a stale mapped port after Testcontainers recycles the container.
 */
abstract class RabbitMqIntegrationTest : PostgresIntegrationTest() {
    companion object {
        val rabbit: RabbitMQContainer =
            RabbitMQContainer("rabbitmq:4-management").also { container ->
                if (!container.isRunning) {
                    container.start()
                }
            }

        @DynamicPropertySource
        @JvmStatic
        fun registerRabbit(registry: DynamicPropertyRegistry) {
            registry.add("spring.rabbitmq.host", rabbit::getHost)
            registry.add("spring.rabbitmq.port") { rabbit.amqpPort.toString() }
            registry.add("spring.rabbitmq.username", rabbit::getAdminUsername)
            registry.add("spring.rabbitmq.password", rabbit::getAdminPassword)
            // Keep gateway/flow tests deterministic: don't drain the queue via SMTP.
            registry.add("samliothek.notification.mail.enabled") { "false" }
            registry.add("spring.rabbitmq.listener.simple.auto-startup") { "false" }
        }
    }
}
