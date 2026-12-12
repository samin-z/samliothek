package com.samliothek.notification.amqp

import org.springframework.amqp.core.Binding
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.Queue
import org.springframework.amqp.core.TopicExchange
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.amqp.autoconfigure.RabbitTemplateCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

@Configuration
@Profile("rabbit")
internal class NotificationAmqpConfig(
    @Value("\${samliothek.notification.exchange}") private val exchangeName: String,
    @Value("\${samliothek.notification.queue}") private val queueName: String,
    @Value("\${samliothek.notification.routing-key}") private val routingKey: String,
) {
    @Bean
    fun notificationExchange(): TopicExchange = TopicExchange(exchangeName, true, false)

    @Bean
    fun notificationQueue(): Queue = Queue(queueName, true)

    @Bean
    fun notificationBinding(
        notificationQueue: Queue,
        notificationExchange: TopicExchange,
    ): Binding = BindingBuilder.bind(notificationQueue).to(notificationExchange).with(routingKey)

    @Bean
    fun notificationMessageConverter(): MessageConverter = JacksonJsonMessageConverter()

    @Bean
    fun notificationRabbitTemplateCustomizer(notificationMessageConverter: MessageConverter): RabbitTemplateCustomizer =
        RabbitTemplateCustomizer { template: RabbitTemplate ->
            template.messageConverter = notificationMessageConverter
        }

    @Bean
    fun rabbitListenerContainerFactory(
        connectionFactory: ConnectionFactory,
        notificationMessageConverter: MessageConverter,
    ): SimpleRabbitListenerContainerFactory =
        SimpleRabbitListenerContainerFactory().apply {
            setConnectionFactory(connectionFactory)
            setMessageConverter(notificationMessageConverter)
        }
}
