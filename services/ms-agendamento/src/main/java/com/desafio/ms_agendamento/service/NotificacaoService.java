package com.desafio.ms_agendamento.service;

import com.desafio.ms_agendamento.domain.entity.Paciente;
import com.desafio.ms_agendamento.infrastructure.exception.model.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificacaoService {

    private final JavaMailSender mailSender;

    @Value(value = "${spring.mail.username}")
    private String remetente;

    @Async
    public void notificarAgendamentoConsulta(Paciente paciente, String horarioConsulta, String nomeMedico,
                                             String crm, UUID idConsulta) {
        String corpoEmail = "Olá " + paciente.getNome() + ",\n\n" +
                "Sua consulta foi agendada com sucesso!\n\n" +
                "Detalhes da Consulta:\n" +
                "Data e Hora: " + horarioConsulta + "\n" +
                "Médico: " + nomeMedico + "\n" +
                "CRM: " + crm + "\n" +
                "ID da Consulta: " + idConsulta + "\n\n" +
                "Atenciosamente,\n" +
                "Equipe de Agendamento";

        enviarEmail(paciente.getEmail(), "Agendamento de Consulta", corpoEmail);
    }

    @Async
    public void notificarConsultaRemarcada(Paciente paciente, String horarioConsulta, String codigoConsulta) {
        String corpoEmail = "Olá " + paciente.getNome() + ",\n\n" +
                "Sua consulta foi remarcada com sucesso!\n\n" +
                "Detalhes da Consulta Remarcada:\n" +
                "Nova Data e Hora: " + horarioConsulta + "\n" +
                "ID da Consulta: " + codigoConsulta + "\n\n" +
                "Atenciosamente,\n" +
                "Equipe de Agendamento";

        enviarEmail(paciente.getEmail(), "Remarcação de Consulta", corpoEmail);
    }

    @Async
    public void notificarCancelamentoConsulta(Paciente paciente, String codigoConsulta) {
        String corpoEmail = "Olá " + paciente.getNome() + ",\n\n" +
                "Sua consulta foi cancelada com sucesso!\n\n" +
                "ID da Consulta Cancelada: " + codigoConsulta + "\n\n" +
                "Atenciosamente,\n" +
                "Equipe de Agendamento";

        enviarEmail(paciente.getEmail(), "Cancelamento de Consulta", corpoEmail);
    }

    @Async
    public void notificarAgendamentoProcedimento(Paciente paciente, String horarioProcedimento, String procedimento, UUID idProcedimento) {
        String corpoEmail = "Olá " + paciente.getNome() + ",\n\n" +
                "Seu procedimento foi agendado com sucesso!\n\n" +
                "Detalhes do Procedimento:\n" +
                "Data e Hora: " + horarioProcedimento + "\n" +
                "ID do Procedimento: " + idProcedimento + "\n\n" +
                "Procedimento a ser realizado: " + procedimento + "\n\n" +
                "Atenciosamente,\n" +
                "Equipe de Agendamento";

        enviarEmail(paciente.getEmail(), "Agendamento de Procedimento", corpoEmail);
    }

    @Async
    public void notificarProcedimentoRemarcado(Paciente paciente, String horarioProcedimento, String codigoProcedimento) {
        String corpoEmail = "Olá " + paciente.getNome() + ",\n\n" +
                "Seu procedimento foi remarcado com sucesso!\n\n" +
                "Detalhes do Procedimento Remarcado:\n" +
                "Nova Data e Hora: " + horarioProcedimento + "\n" +
                "ID do Procedimento: " + codigoProcedimento + "\n\n" +
                "Atenciosamente,\n" +
                "Equipe de Agendamento";

        enviarEmail(paciente.getEmail(), "Remarcação de Procedimento", corpoEmail);
    }

    @Async
    public void notificarCancelamentoProcedimento(Paciente paciente, String codigoProcedimento) {
        String corpoEmail = "Olá " + paciente.getNome() + ",\n\n" +
                "Seu procedimento foi cancelado com sucesso!\n\n" +
                "ID do Procedimento Cancelado: " + codigoProcedimento + "\n\n" +
                "Atenciosamente,\n" +
                "Equipe de Agendamento";

        enviarEmail(paciente.getEmail(), "Cancelamento de Procedimento", corpoEmail);
    }

    @Async
    public void notificarContaCriada(Paciente paciente) {
        String corpoEmail = "Olá " + paciente.getNome() + ",\n\n" +
                "Sua conta foi criada com sucesso!\n\n" +
                "Estamos felizes em tê-lo conosco.\n\n" +
                "Atenciosamente,\n" +
                "Equipe de Agendamento";

        enviarEmail(paciente.getEmail(), "Conta Criada com Sucesso", corpoEmail);
    }

    private void enviarEmail(String destinatatio, String assunto, String corpoEmail) {
        try {
            var mensagem = new SimpleMailMessage();
            mensagem.setFrom(remetente);
            mensagem.setTo(destinatatio);
            mensagem.setSubject(assunto);
            mensagem.setText(corpoEmail);
            mailSender.send(mensagem);
        } catch (MailException ex) {
            log.error("Erro ao enviar email para {}: {}", destinatatio, ex.getMessage());
            throw new BadRequestException("Não foi possível enviar o email de notificação.");
        }
    }
}
