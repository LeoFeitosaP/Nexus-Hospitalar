package com.desafio.ms_agendamento.service;

import com.desafio.ms_agendamento.domain.dto.request.AtualizarAgendamentoRequestDto;
import com.desafio.ms_agendamento.domain.dto.request.ProcedimentoRequestDto;
import com.desafio.ms_agendamento.domain.dto.response.procedimento.ProcedimentoMarcadoResponseDto;
import com.desafio.ms_agendamento.domain.dto.response.procedimento.ProcedimentoResponseDto;
import com.desafio.ms_agendamento.domain.entity.Paciente;
import com.desafio.ms_agendamento.infrastructure.client.ProcedimentoClientService;
import com.desafio.ms_agendamento.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_agendamento.infrastructure.exception.model.NotFoundException;
import com.desafio.ms_agendamento.infrastructure.producer.AgendamentoProducer;
import com.desafio.ms_agendamento.repository.PacienteRepository;
import jakarta.ws.rs.ForbiddenException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProcedimentoAgendamentoService {

    private final ProcedimentoClientService procedimentoClientService;
    private final AgendamentoProducer producer;
    private final PacienteRepository pacienteRepository;
    private final NotificacaoService notificacaoService;

    public ProcedimentoResponseDto agendarProcedimento(ProcedimentoRequestDto dto) {
        var paciente = buscarPacientePorCpf(dto.cpf());
        validarHorarioProcedimento(dto.horario());

        procedimentoClientService.checarDisponibilidadeProcedimento(dto.cpf(), dto.horario(), dto.procedimento());

        var idProcedimento = producer.enviarMensagemProcedimentoCriado(paciente.getNome(), paciente.getCpf(),
                dto.horario(), dto.procedimento());

        notificacaoService.notificarAgendamentoProcedimento(paciente, formatarDataHora(dto.horario()), dto.procedimento(), idProcedimento);

        return new ProcedimentoResponseDto(
                "O procedimento de " + paciente.getNome() + " foi marcado para " + formatarDataHora(dto.horario()),
                "Código do procedimento: " + idProcedimento);
    }

    public ProcedimentoMarcadoResponseDto buscarProcedimentoPorId(String idProcedimento, Jwt jwt) {
        var procedimento = procedimentoClientService.buscarProcedimentoPorId(idProcedimento);

        validarTokenPaciente(procedimento.cpfPaciente(), jwt);

        return procedimento;
    }

    public ProcedimentoResponseDto agendarEReagendarProcedimento(AtualizarAgendamentoRequestDto dto) {
        var paciente = buscarPacientePorCpf(dto.cpf());
        validarHorarioProcedimento(dto.horarioProcedimento());

        procedimentoClientService.marcarERemarcarProcedimento(dto);

        notificacaoService.notificarProcedimentoRemarcado(paciente, formatarDataHora(dto.horarioProcedimento()), dto.codigo());

        return new ProcedimentoResponseDto(
                "O procedimento de " + paciente.getNome() + " foi marcado/reagendado para " + formatarDataHora(dto.horarioProcedimento()),
                "Código do procedimento: " + dto.codigo());

    }

    public void desmarcarProcedimento(String idProcedimento, Jwt jwt) {
        var procedimento = procedimentoClientService.buscarProcedimentoPorId(idProcedimento);

        var paciente = validarTokenPaciente(procedimento.cpfPaciente(), jwt);

        producer.enviarMensagemProcedimentoCancelado(idProcedimento);

        notificacaoService.notificarCancelamentoProcedimento(paciente, idProcedimento);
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

    private void validarHorarioProcedimento(LocalDateTime horarioConsulta) {
        if (horarioConsulta.getMinute() % 10 != 0) {
            throw new BadRequestException("O horário da consulta deve ser em intervalos de 10 minutos.");
        }
    }
}
