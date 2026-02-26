package com.desafio.ms_centro_cirurgico.infrastructure.configuration;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfiguration {

    public static final String EXCHANGE_NAME = "agendamento.event";
    public static final String PROCEDIMENTO_CRIADO_QUEUE = "procedimento.criado.queue";
    public static final String PROCEDIMENTO_DELETADO_QUEUE = "procedimento.deletado.queue";
    public static final String PROCEDIMENTO_CRIADO_MEDICO_QUEUE = "procedimento.criado.medico.queue";


    public static final String PROCEDIMENTO_CRIADO_EVENT_RK = "procedimento.solicitacao.criado";
    public static final String PROCEDIMENTO_DELETADO_EVENT_RK = "procedimento.solicitacao.deletado";
    public static final String PROCEDIMENTO_CRIADO_MEDICO_EVENT_RK = "procedimento.solicitacao.criado.medico";

    public static final String DLX_NAME = "procedimento.event.dlx";
    public static final String DLQ_PROCEDIMENTO_CRIADO = "procedimento.criado.dlq";
    public static final String DLQ_PROCEDIMENTO_DELETADO = "procedimento.deletado.dlq";
    public static final String DLQ_PROCEDIMENTO_CRIADO_MEDICO = "procedimento.criado.medico.dlq";

    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX_NAME);
    }

    @Bean
    public Queue dlqQueueProcedimentoCriado() {
        return QueueBuilder.durable(DLQ_PROCEDIMENTO_CRIADO).build();
    }

    @Bean
    public Queue dlqQueueProcedimentoDeletado() {
        return QueueBuilder.durable(DLQ_PROCEDIMENTO_DELETADO).build();
    }

    @Bean
    public Queue dlqQueueProcedimentoCriadoMedico() {
        return QueueBuilder.durable(DLQ_PROCEDIMENTO_CRIADO_MEDICO).build();
    }

    @Bean
    public Binding dlqBindingProcedimentoCriado(Queue dlqQueueProcedimentoCriado, DirectExchange dlxExchange) {
        return BindingBuilder.bind(dlqQueueProcedimentoCriado).to(dlxExchange).with("procedimento.criado.dlq.rk");
    }

    @Bean
    public Binding dlqBindingProcedimentoDeletado(Queue dlqQueueProcedimentoDeletado, DirectExchange dlxExchange) {
        return BindingBuilder.bind(dlqQueueProcedimentoDeletado).to(dlxExchange).with("procedimento.deletado.dlq.rk");
    }

    @Bean
    public Binding dlqBindingProcedimentoCriadoMedico(Queue dlqQueueProcedimentoCriadoMedico, DirectExchange dlxExchange) {
        return BindingBuilder.bind(dlqQueueProcedimentoCriadoMedico).to(dlxExchange).with("procedimento.criado.medico.dlq.rk");
    }

    @Bean
    public TopicExchange procedimentoEventExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue procedimentoCriadoQueue() {
        return QueueBuilder.durable(PROCEDIMENTO_CRIADO_QUEUE)
                .deadLetterExchange(DLX_NAME)
                .deadLetterRoutingKey("procedimento.criado.dlq.rk")
                .build();
    }

    @Bean
    public Queue procedimentoDeletadoQueue() {
        return QueueBuilder.durable(PROCEDIMENTO_DELETADO_QUEUE)
                .deadLetterExchange(DLX_NAME)
                .deadLetterRoutingKey("procedimento.deletado.dlq.rk")
                .build();
    }

    @Bean
    public Queue procedimentoCriadoMedicoQueue() {
        return QueueBuilder.durable(PROCEDIMENTO_CRIADO_MEDICO_QUEUE)
                .deadLetterExchange(DLX_NAME)
                .deadLetterRoutingKey("procedimento.criado.medico.dlq.rk")
                .build();
    }

    @Bean
    public Binding procedimentoCriadoBinding(Queue procedimentoCriadoQueue, TopicExchange procedimentoEventExchange) {
        return BindingBuilder.bind(procedimentoCriadoQueue).to(procedimentoEventExchange).with(PROCEDIMENTO_CRIADO_EVENT_RK);
    }

    @Bean
    public Binding procedimentoDeletadoBinding(Queue procedimentoDeletadoQueue, TopicExchange procedimentoEventExchange) {
        return BindingBuilder.bind(procedimentoDeletadoQueue).to(procedimentoEventExchange).with(PROCEDIMENTO_DELETADO_EVENT_RK);
    }

    @Bean
    public Binding procedimentoCriadoMedicoBinding(Queue procedimentoCriadoMedicoQueue, TopicExchange procedimentoEventExchange) {
        return BindingBuilder.bind(procedimentoCriadoMedicoQueue).to(procedimentoEventExchange).with(PROCEDIMENTO_CRIADO_MEDICO_EVENT_RK);
    }

    @Bean
    public JacksonJsonMessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
