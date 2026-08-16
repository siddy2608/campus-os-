package com.campusos.config.rabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String CAMPUS_EVENTS_EXCHANGE = "campusos.events";
    public static final String ADMIN_ADMISSIONS_QUEUE = "campusos.admin.admissions";

    @Bean
    public TopicExchange campusEventsExchange() {
        return new TopicExchange(CAMPUS_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public Queue adminAdmissionsQueue() {
        return new Queue(ADMIN_ADMISSIONS_QUEUE, true);
    }

    @Bean
    public Binding admissionEventsBinding(Queue adminAdmissionsQueue, TopicExchange campusEventsExchange) {
        return BindingBuilder.bind(adminAdmissionsQueue).to(campusEventsExchange).with("admission.#");
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter converter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(converter);
        return rabbitTemplate;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter converter
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter);
        return factory;
    }
}
