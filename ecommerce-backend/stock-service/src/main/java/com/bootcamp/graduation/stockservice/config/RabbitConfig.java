package com.bootcamp.graduation.stockservice.config;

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

    @Value("${stock.rabbit.exchange}")
    private String exchangeName;

    @Value("${stock.rabbit.reserveRequestedRoutingKey}")
    private String reserveRequestedRoutingKey;

    @Value("${stock.rabbit.reserveRequestedQueue}")
    private String reserveRequestedQueueName;

    @Value("${stock.rabbit.dlx}")
    private String dlxName;

    @Value("${stock.rabbit.dlq}")
    private String dlqName;

    @Bean
    public TopicExchange stockEventsExchange() {
        return ExchangeBuilder.topicExchange(exchangeName).durable(true).build();
    }

    @Bean
    public TopicExchange stockDlxExchange() {
        return ExchangeBuilder.topicExchange(dlxName).durable(true).build();
    }

    @Bean
    public Queue reserveRequestedQueue() {
        return QueueBuilder.durable(reserveRequestedQueueName)
                .withArgument("x-dead-letter-exchange", dlxName)
                .withArgument("x-dead-letter-routing-key", "stock.reserve.dlq")
                .build();
    }

    @Bean
    public Queue stockDlq() {
        return QueueBuilder.durable(dlqName).build();
    }

    @Bean
    public Binding bindingReserveRequested(Queue reserveRequestedQueue,
                                            TopicExchange stockEventsExchange) {
        return BindingBuilder.bind(reserveRequestedQueue)
                .to(stockEventsExchange)
                .with(reserveRequestedRoutingKey);
    }

    @Bean
    public Binding bindingStockDlq(Queue stockDlq, TopicExchange stockDlxExchange) {
        return BindingBuilder.bind(stockDlq)
                .to(stockDlxExchange)
                .with("stock.reserve.dlq");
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
