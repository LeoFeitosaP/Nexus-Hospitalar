package com.desafio.ms_clinica.infrastructure.configuration;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfiguration {

    public static final String EXCHANGE_NAME = "agendamento.event";
    public static final String CONSULTA_CRIADA_QUEUE = "consulta.criada.queue";
    public static final String CONSULTA_DELETADA_QUEUE = "consulta.deletada.queue";

    public static final String CONSULTA_CRIADA_EVENT_RK = "consulta.solicitacao.criada";
    public static final String CONSULTA_DELETADA_EVENT_RK = "consulta.solicitacao.deletada";

    public static final String DLX_NAME = "consulta.event.dlx";
    public static final String DLQ_CONSULTA_CRIADA = "consulta.criada.dlq";
    public static final String DLQ_CONSULTA_DELETADA = "consulta.deletada.dlq";

    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX_NAME);
    }

    @Bean
    public Queue dlqQueueConsultaCriada() {
        return QueueBuilder.durable(DLQ_CONSULTA_CRIADA).build();
    }

    @Bean
    public Queue dlqQueueConsultaDeletada() {
        return QueueBuilder.durable(DLQ_CONSULTA_DELETADA).build();
    }

    @Bean
    public Binding dlqBindingConsultaCriada(Queue dlqQueueConsultaCriada, DirectExchange dlxExchange) {
        return BindingBuilder.bind(dlqQueueConsultaCriada).to(dlxExchange).with("consulta.criada.dlq.rk");
    }

    @Bean
    public Binding dlqBindingConsultaDeletada(Queue dlqQueueConsultaDeletada, DirectExchange dlxExchange) {
        return BindingBuilder.bind(dlqQueueConsultaDeletada).to(dlxExchange).with("consulta.deletada.dlq.rk");
    }

    @Bean
    public TopicExchange consultaEventExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue consultaCriadaQueue() {
        return QueueBuilder.durable(CONSULTA_CRIADA_QUEUE)
                .deadLetterExchange(DLX_NAME)
                .deadLetterRoutingKey("consulta.criada.dlq.rk")
                .build();
    }

    @Bean
    public Queue consultaDeletadaQueue() {
        return QueueBuilder.durable(CONSULTA_DELETADA_QUEUE)
                .deadLetterExchange(DLX_NAME)
                .deadLetterRoutingKey("consulta.deletada.dlq.rk")
                .build();
    }

    @Bean
    public Binding consultaCriadaBinding(Queue consultaCriadaQueue, TopicExchange consultaEventExchange) {
        return BindingBuilder.bind(consultaCriadaQueue).to(consultaEventExchange).with(CONSULTA_CRIADA_EVENT_RK);
    }

    @Bean
    public Binding consultaDeletadaBinding(Queue consultaDeletadaQueue, TopicExchange consultaEventExchange) {
        return BindingBuilder.bind(consultaDeletadaQueue).to(consultaEventExchange).with(CONSULTA_DELETADA_EVENT_RK);
    }

    @Bean
    public JacksonJsonMessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
