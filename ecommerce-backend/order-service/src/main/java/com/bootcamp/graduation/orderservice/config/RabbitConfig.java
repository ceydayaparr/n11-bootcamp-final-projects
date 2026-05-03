package com.bootcamp.graduation.orderservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitConfig {

    // Stock side (shared exchange)
    @Value("${stock.rabbit.exchange}")
    private String stockExchange;

    @Value("${stock.rabbit.reservedRoutingKey}")
    private String reservedRoutingKey;

    @Value("${stock.rabbit.rejectedRoutingKey}")
    private String rejectedRoutingKey;

    // Order side
    @Value("${order.rabbit.reservedQueue}")
    private String reservedQueue;

    @Value("${order.rabbit.rejectedQueue}")
    private String rejectedQueue;

    @Value("${order.rabbit.dlxExchange}")
    private String orderDlxExchange;

    @Value("${order.rabbit.createdDlq}")
    private String createdDlq;

    @Bean
    public TopicExchange stockEventsExchange() {
        return ExchangeBuilder.topicExchange(stockExchange).durable(true).build();
    }

    @Bean
    public TopicExchange ordersDlxExchange() {
        return ExchangeBuilder.topicExchange(orderDlxExchange).durable(true).build();
    }

    @Bean
    public Queue orderStockReservedQueue() {
        return QueueBuilder.durable(reservedQueue)
                .withArgument("x-dead-letter-exchange", orderDlxExchange)
                .withArgument("x-dead-letter-routing-key", "order.dlq")
                .build();
    }

    @Bean
    public Queue orderStockRejectedQueue() {
        return QueueBuilder.durable(rejectedQueue)
                .withArgument("x-dead-letter-exchange", orderDlxExchange)
                .withArgument("x-dead-letter-routing-key", "order.dlq")
                .build();
    }

    @Bean
    public Queue orderCreatedDlq() {
        return QueueBuilder.durable(createdDlq).build();
    }

    @Bean
    public Binding bindingReserved(Queue orderStockReservedQueue, TopicExchange stockEventsExchange) {
        return BindingBuilder.bind(orderStockReservedQueue)
                .to(stockEventsExchange).with(reservedRoutingKey);
    }

    @Bean
    public Binding bindingRejected(Queue orderStockRejectedQueue, TopicExchange stockEventsExchange) {
        return BindingBuilder.bind(orderStockRejectedQueue)
                .to(stockEventsExchange).with(rejectedRoutingKey);
    }

    @Bean
    public Binding bindingOrderDlq(Queue orderCreatedDlq, TopicExchange ordersDlxExchange) {
        return BindingBuilder.bind(orderCreatedDlq).to(ordersDlxExchange).with("order.dlq");
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter jacksonMessageConverter) {
        if (connectionFactory instanceof CachingConnectionFactory ccf) {
            ccf.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
            ccf.setPublisherReturns(true);
        }
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMandatory(true);
        template.setMessageConverter(jacksonMessageConverter);
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter jacksonMessageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jacksonMessageConverter);
        return factory;
    }
}
