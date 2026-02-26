package com.desafio.ms_clinica.service;

import com.desafio.ms_clinica.domain.entity.Medico;
import com.desafio.ms_clinica.infrastructure.exception.model.BadRequestException;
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
    public void notificarAgendamentoConsulta(Medico medico, String horarioConsulta, String nomePaciente, UUID idConsulta) {
        String corpoEmail = "Olá Doutor(a) " + medico.getNome() + ",\n\n" +
                "Uma consulta foi agendada com você!\n\n" +
                "Detalhes da Consulta:\n" +
                "Data e Hora: " + horarioConsulta + "\n" +
                "Paciente: " + nomePaciente + "\n" +
                "ID da Consulta: " + idConsulta + "\n\n" +
                "Atenciosamente,\n" +
                "Equipe de Agendamento";

        enviarEmail(medico.getEmail(), "Agendamento de Consulta", corpoEmail);
    }

    @Async
    public void notificarConsultaRemarcada(Medico medico, String horarioConsulta, String codigoConsulta) {
        String corpoEmail = "Olá Doutor(a) " + medico.getNome() + ",\n\n" +
                "Um de seus agendamentos foi remarcado!\n\n" +
                "Detalhes da Consulta Remarcada:\n" +
                "Nova Data e Hora: " + horarioConsulta + "\n" +
                "ID da Consulta: " + codigoConsulta + "\n\n" +
                "Atenciosamente,\n" +
                "Equipe de Agendamento";

        enviarEmail(medico.getEmail(), "Remarcação de Consulta", corpoEmail);
    }

    @Async
    public void notificarCancelamentoConsulta(Medico medico, String codigoConsulta) {
        String corpoEmail = "Olá Doutor(a) " + medico.getNome() + ",\n\n" +
                "Uma de suas consultas foi cancelada!\n\n" +
                "ID da Consulta Cancelada: " + codigoConsulta + "\n\n" +
                "Atenciosamente,\n" +
                "Equipe de Agendamento";

        enviarEmail(medico.getEmail(), "Cancelamento de Consulta", corpoEmail);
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
