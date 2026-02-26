package com.desafio.ms_agendamento.infrastructure.producer;

import com.desafio.ms_agendamento.domain.dto.event.*;
import com.desafio.ms_agendamento.domain.dto.response.consulta.ConsultaCriadaResponseDto;
import com.desafio.ms_agendamento.infrastructure.exception.model.BadRequestException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class AgendamentoProducer {

    private final RabbitTemplate rabbitTemplate;
    private static final String EXCHANGE_NAME = "agendamento.event";

    public AgendamentoProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public UUID enviarMensagemProcedimentoCriado(String nomePaciente, String cpfPaciente, LocalDateTime horarioProcedimento, String nomeProcedimento) {
        var dto = new ProcedimentoCriadoEventDto(nomePaciente, cpfPaciente, horarioProcedimento, nomeProcedimento);

        var resposta = rabbitTemplate.convertSendAndReceiveAsType(
                EXCHANGE_NAME,
                "procedimento.solicitacao.criado",
                dto,
                new ParameterizedTypeReference<ListenerProcedimentoResponseDto>() {
                }
            );

        if (resposta == null) {
            throw new BadRequestException("Procedimento de alta complexidade só pode ser agendado com código prévio.");
        }

        return resposta.idProcedimento();
    }

    public void enviarMensagemProcedimentoCancelado(String idProcedimento) {
        try {
            var dto = new ProcedimentoDesmarcadoEventDto(idProcedimento);
            rabbitTemplate.convertAndSend(
                    EXCHANGE_NAME,
                    "procedimento.solicitacao.deletado",
                    dto
            );

        } catch (Exception ex) {
            throw new BadRequestException("Erro ao enviar mensagem de agendamento cancelado");
        }
    }

    public ConsultaCriadaResponseDto enviarMensagemConsultaCriada(String nomePaciente, String cpfPaciente, LocalDateTime horarioConsulta, String idMedico) {
        var dto = new ConsultaCriadaEventDto(nomePaciente, cpfPaciente, horarioConsulta, idMedico);

        var resposta = rabbitTemplate.convertSendAndReceiveAsType(
                EXCHANGE_NAME,
                "consulta.solicitacao.criada",
                dto,
                new ParameterizedTypeReference<ConsultaCriadaResponseDto>() {

                }
            );

        if(resposta == null) {
            throw new BadRequestException("Erro ao agendar consulta.");
        }

        return resposta;
    }

    public void enviarMensagemConsultaCancelada(String idConsulta) {
        try {
            var dto = new ConsultaDesmarcadaEventDto(idConsulta);
            rabbitTemplate.convertAndSend(
                    EXCHANGE_NAME,
                    "consulta.solicitacao.deletada",
                    dto
            );

        } catch (Exception ex) {
            throw new BadRequestException("Erro ao enviar mensagem de agendamento cancelado");
        }
    }
}
