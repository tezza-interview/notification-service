package com.tezza.lending.notification.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    TopicExchange lendingEventsExchange(@Value("${lending.events.exchange}") String exchange) {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    Queue notificationEventsQueue(@Value("${lending.events.queue}") String queueName) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    Binding loanCreatedBinding(Queue notificationEventsQueue, TopicExchange lendingEventsExchange) {
        return BindingBuilder.bind(notificationEventsQueue).to(lendingEventsExchange).with("loan.#");
    }

    @Bean
    Binding repaymentBinding(Queue notificationEventsQueue, TopicExchange lendingEventsExchange) {
        return BindingBuilder.bind(notificationEventsQueue).to(lendingEventsExchange).with("repayment.#");
    }

    @Bean
    Binding lateFeeBinding(Queue notificationEventsQueue, TopicExchange lendingEventsExchange) {
        return BindingBuilder.bind(notificationEventsQueue).to(lendingEventsExchange).with("late.#");
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}