package com.desafio.ms_agendamento.service;

import com.desafio.ms_agendamento.domain.dto.request.AtualizarAgendamentoRequestDto;
import com.desafio.ms_agendamento.domain.dto.request.consulta.MarcarConsultaEspecialidadeRequestDto;
import com.desafio.ms_agendamento.domain.dto.request.consulta.MarcarConsultaMedicoDto;
import com.desafio.ms_agendamento.domain.dto.response.consulta.BuscarConsultaResponseDto;
import com.desafio.ms_agendamento.domain.dto.response.consulta.ConsultaRemarcadaResponseDto;
import com.desafio.ms_agendamento.domain.dto.response.consulta.ConsultaResponseDto;
import com.desafio.ms_agendamento.domain.entity.Paciente;
import com.desafio.ms_agendamento.infrastructure.client.ConsultaClientService;
import com.desafio.ms_agendamento.infrastructure.exception.model.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import com.desafio.ms_agendamento.infrastructure.exception.model.NotFoundException;
import com.desafio.ms_agendamento.infrastructure.producer.AgendamentoProducer;
import com.desafio.ms_agendamento.repository.PacienteRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ConsultaAgendamentoService {

    private final ConsultaClientService consultaClientService;
    private final AgendamentoProducer producer;
    private final PacienteRepository pacienteRepository;
    private final NotificacaoService notificacaoService;

    public ConsultaResponseDto agendarConsultaPorEspecialidade(MarcarConsultaEspecialidadeRequestDto dto) {
        var paciente = buscarPacientePorCpf(dto.cpfPaciente());
        validarHorarioConsulta(dto.horarioConsulta());

        var idMedico = consultaClientService.validarConflitoHorarioEspecialidade(dto.horarioConsulta(),
                dto.cpfPaciente(), dto.especialidade().toUpperCase());

        var infoConsulta = producer.enviarMensagemConsultaCriada(paciente.getNome(), paciente.getCpf(),
                dto.horarioConsulta(), idMedico.mensagem());

        notificacaoService.notificarAgendamentoConsulta(paciente, formatarDataHora(dto.horarioConsulta()),
                infoConsulta.nomeMedico(), infoConsulta.crm(), infoConsulta.idConsulta());


        return new ConsultaResponseDto(
                "A consulta de " + paciente.getNome() + " foi marcada para " + formatarDataHora(dto.horarioConsulta()) + " com o(a) doutor(a) " + infoConsulta.nomeMedico(),
                "Código da consulta: " + infoConsulta.idConsulta(),
                "CRM do médico: " + infoConsulta.crm(),
                dto.especialidade()
        );
    }

    public ConsultaResponseDto agendarConsultaPorIdMedico(MarcarConsultaMedicoDto dto, String idMedico) {
        var paciente = buscarPacientePorCpf(dto.cpfPaciente());
        validarHorarioConsulta(dto.horarioConsulta());

        var especialidade = consultaClientService.validarConflitoHorarioMedico(dto.horarioConsulta(),
                dto.cpfPaciente(), idMedico);

        var infoConsulta = producer.enviarMensagemConsultaCriada(paciente.getNome(), paciente.getCpf(),
                dto.horarioConsulta(), idMedico);

        notificacaoService.notificarAgendamentoConsulta(paciente, formatarDataHora(dto.horarioConsulta()),
                infoConsulta.nomeMedico(), infoConsulta.crm(), infoConsulta.idConsulta());

        return new ConsultaResponseDto(
                "A consulta de " + paciente.getNome() + " foi marcada para " + formatarDataHora(dto.horarioConsulta()) + " com o(a) doutor(a) " + infoConsulta.nomeMedico(),
                "Código da consulta: " + infoConsulta.idConsulta(),
                "CRM do médico: " + infoConsulta.crm(),
                StringUtils.capitalize(especialidade.mensagem().toLowerCase())
        );
    }

    public ConsultaRemarcadaResponseDto remarcarConsulta(AtualizarAgendamentoRequestDto dto) {
        var paciente = buscarPacientePorCpf(dto.cpf());
        validarHorarioConsulta(dto.horarioProcedimento());

        consultaClientService.remarcarConsulta(dto);

        notificacaoService.notificarConsultaRemarcada(paciente, formatarDataHora(dto.horarioProcedimento()), dto.codigo());

        return new ConsultaRemarcadaResponseDto(
                "A consulta de " + paciente.getNome() + " foi reagendada para " + formatarDataHora(dto.horarioProcedimento()),
                "Código da consulta: " + dto.codigo()
        );
    }

    public BuscarConsultaResponseDto buscarConsultaPorId(String idConsulta, Jwt jwt) {
        var consulta = consultaClientService.buscarConsultaPorId(idConsulta);

        validarTokenPaciente(consulta.cpfPaciente(), jwt);

        return consulta;
    }

    public void desmarcarConsulta(String idConsulta, Jwt jwt) {
        var consulta = consultaClientService.buscarConsultaPorId(idConsulta);

        var paciente = validarTokenPaciente(consulta.cpfPaciente(), jwt);

        producer.enviarMensagemConsultaCancelada(idConsulta);

        notificacaoService.notificarCancelamentoConsulta(paciente, idConsulta);
    }

    private Paciente buscarPacientePorCpf(String cpf) {
        var paciente = pacienteRepository.findByCpf(cpf);
        if (paciente == null)
            throw new NotFoundException("Paciente não encontrado para o CPF informado.");
        return paciente;
    }

    private Paciente validarTokenPaciente(String cpf, Jwt jwt) {
        var pacienteCpf = jwt.getClaimAsString("preferred_username");

        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        List<String> roles = Collections.emptyList();

        if (realmAccess != null && realmAccess.containsKey("roles")) {
            roles = (List<String>) realmAccess.get("roles");
        }

        boolean isAdmin = roles.contains("ROLE_ADMIN");
        boolean isDonoDoRecurso = pacienteCpf != null && pacienteCpf.equals(cpf);

        if (!isAdmin && !isDonoDoRecurso) {
            throw new ForbiddenException("Acesso negado.");
        }

        return buscarPacientePorCpf(cpf);
    }

    private String formatarDataHora(LocalDateTime dataHora) {
        var formatter = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy", Locale.forLanguageTag("pt-BR"));
        return dataHora.format(formatter);
    }

    private void validarHorarioConsulta(LocalDateTime horarioConsulta) {
        if (horarioConsulta.getMinute() % 10 != 0) {
            throw new BadRequestException("O horário da consulta deve ser em intervalos de 10 minutos.");
        }
    }
}


