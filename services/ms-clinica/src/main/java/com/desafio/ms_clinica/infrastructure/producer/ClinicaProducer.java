package com.desafio.ms_clinica.infrastructure.producer;

import com.desafio.ms_clinica.domain.dto.event.ListenerProcedimentoResponseDto;
import com.desafio.ms_clinica.domain.dto.request.ProcedimentoSolicitadoMedicoDto;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ClinicaProducer {

    private final RabbitTemplate rabbitTemplate;
    private static final String EXCHANGE_NAME = "agendamento.event";

    public ClinicaProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public UUID enviarMensagemProcedimentoSolicitadoMedico(ProcedimentoSolicitadoMedicoDto dto) {

        var resposta = rabbitTemplate.convertSendAndReceiveAsType(
                EXCHANGE_NAME,
                "procedimento.solicitacao.criado.medico",
                dto,
                new ParameterizedTypeReference<ListenerProcedimentoResponseDto>() {
                }
        );

        if (resposta == null) {
            throw new IllegalStateException("Nenhuma resposta recebida para o procedimento solicitado.");
        }

        return resposta.idProcedimento();
    }
}
