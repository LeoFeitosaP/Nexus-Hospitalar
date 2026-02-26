package com.desafio.ms_centro_cirurgico.service;

import com.desafio.ms_centro_cirurgico.domain.dto.event.ProcedimentoCriadoPorMedicoEventDto;
import com.desafio.ms_centro_cirurgico.domain.dto.request.MarcarProcedimentoRequestDto;
import com.desafio.ms_centro_cirurgico.domain.dto.response.ProcedimentoMarcadoResponseDto;
import com.desafio.ms_centro_cirurgico.domain.dto.event.ProcedimentoMarcadoEventDto;
import com.desafio.ms_centro_cirurgico.domain.entity.Procedimento;
import com.desafio.ms_centro_cirurgico.domain.entity.ProcedimentoMarcado;
import com.desafio.ms_centro_cirurgico.domain.enums.PrioridadeEnum;
import com.desafio.ms_centro_cirurgico.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_centro_cirurgico.infrastructure.exception.model.ConflictException;
import com.desafio.ms_centro_cirurgico.infrastructure.exception.model.NotFoundException;
import com.desafio.ms_centro_cirurgico.mapper.ProcedimentoMarcadoMapper;
import com.desafio.ms_centro_cirurgico.repository.ProcedimentoMarcadoRepository;
import com.desafio.ms_centro_cirurgico.repository.ProcedimentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProcedimentoMarcadoService {

    private final ProcedimentoMarcadoRepository procedimentoMarcadoRepository;
    private final ProcedimentoRepository procedimentoRepository;

    public ProcedimentoMarcado salvarProcedimentoMarcado(ProcedimentoMarcadoEventDto dto) {
        var procedimentoExistente = Optional.ofNullable(procedimentoRepository.findByNome(dto.nomeProcedimento()))
                .orElseThrow(() -> new NotFoundException("Procedimento não encontrado."));

        if("ALTA".equalsIgnoreCase(procedimentoExistente.getComplexidade().toString())) {
            throw new BadRequestException("Procedimentos de alta complexidade só podem ser agendados com o código do procedimento .");
        }

        var novoAgendamento = ProcedimentoMarcadoMapper.converterParaProcedimentoMarcado(dto);
        novoAgendamento.setPrioridade(PrioridadeEnum.NORMAL);
        novoAgendamento.setIdProcedimento(procedimentoExistente.getIdProcedimento());

        return procedimentoMarcadoRepository.save(novoAgendamento);
    }

    public UUID salvarProcedimentoSolicitadoPorMedico(ProcedimentoCriadoPorMedicoEventDto dto) {
        var procedimentoExistente = procedimentoRepository.findById(dto.idProcedimento());
        if(procedimentoExistente.isEmpty()) throw new NotFoundException("Procedimento não encontrado.");

        var procedimentoMarcado = new ProcedimentoMarcado(
                dto.nomePaciente(),
                dto.cpfPaciente(),
                dto.idProcedimento(),
                PrioridadeEnum.valueOf(dto.prioridade())
        );

        return procedimentoMarcadoRepository.save(procedimentoMarcado).getIdProcedimentoMarcado();
    }

    public ProcedimentoMarcadoResponseDto agendarOuReagendarProcedimentoMarcado(MarcarProcedimentoRequestDto dto) {
        var agendamento = procedimentoMarcadoRepository.findById(dto.codigo())
                .orElseThrow(() -> new NotFoundException("Procedimento marcado não encontrado."));
        validarHorarioProcedimento(dto.horarioProcedimento());


        validarPaciente(agendamento, dto.cpf());
        verificarConflitoHorarioPaciente(dto.cpf(), dto.horarioProcedimento());

        var conflitoExistente = procedimentoMarcadoRepository
                .findByIdProcedimentoAndHorarioProcedimento(agendamento.getIdProcedimento(), dto.horarioProcedimento());

        conflitoExistente.ifPresent(procedimentoMarcado -> resolvercConflitoDeAgendamento(agendamento, procedimentoMarcado));

        agendamento.setHorarioProcedimento(dto.horarioProcedimento());
        procedimentoMarcadoRepository.save(agendamento);

        return converterParaResponseDto(agendamento);
    }

    public ProcedimentoMarcadoResponseDto buscarProcedimentoMarcadoPorId(UUID idProcedimento) {
        var agendamento = procedimentoMarcadoRepository.findById(idProcedimento)
                .orElseThrow(() -> new NotFoundException("Procedimento marcado não encontrado."));

        return converterParaResponseDto(agendamento);
    }

    public boolean verificarConflitoHorarioPaciente(String cpfPaciente, LocalDateTime horarioProcedimento) {
        if(procedimentoMarcadoRepository.existsByCpfPacienteAndHorarioProcedimento(cpfPaciente, horarioProcedimento)) {
            throw new ConflictException("O Paciente já possui um procedimento agendado nesse horário.");
        }
        return false;
    }

    public boolean verificarConflitoHorarioProcedimento(String nomeProcedimento, LocalDateTime horarioProcedimento) {
        var idProcedimento = procedimentoRepository.findByNome(nomeProcedimento).getIdProcedimento();

        if(procedimentoMarcadoRepository.existsByIdProcedimentoAndHorarioProcedimento(idProcedimento, horarioProcedimento)) {
            throw new ConflictException("Já existe um procedimento marcado para esse horário.");
        }

        return false;
    }

    private void validarPaciente(ProcedimentoMarcado agendamento, String cpfPaciente) {
        if (!agendamento.getCpfPaciente().equals(cpfPaciente)) {
            throw new BadRequestException("CPF do paciente não corresponde ao procedimento marcado.");
        }
    }

    private void resolvercConflitoDeAgendamento(ProcedimentoMarcado novoAgendamento, ProcedimentoMarcado agendamentoConflitante) {
        boolean isNovoUrgente = PrioridadeEnum.EMERGENCIA.equals(novoAgendamento.getPrioridade());
        boolean isAntigoNormal = PrioridadeEnum.NORMAL.equals(agendamentoConflitante.getPrioridade());

        if (isNovoUrgente && isAntigoNormal) {
            agendamentoConflitante.setHorarioProcedimento(null);
            procedimentoMarcadoRepository.save(agendamentoConflitante);
        } else {
            throw new ConflictException("Já existe um procedimento marcado para esse horário.");
        }
    }

    private String buscarNomeProcedimento(UUID idProcedimento) {
        return procedimentoRepository.findById(idProcedimento)
                .map(Procedimento::getNome)
                .orElseThrow(() -> new NotFoundException("Procedimento não encontrado."));
    }

    private String formatarDataHora(LocalDateTime dataHora) {
        var formatter = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy", Locale.forLanguageTag("pt-BR"));
        return dataHora.format(formatter);
    }

    private ProcedimentoMarcadoResponseDto converterParaResponseDto(ProcedimentoMarcado agendamento) {
        String nomeProcedimento = buscarNomeProcedimento(agendamento.getIdProcedimento());
        String dataHoraFormatada = formatarDataHora(agendamento.getHorarioProcedimento());

        return new ProcedimentoMarcadoResponseDto(
                agendamento.getIdProcedimentoMarcado(),
                nomeProcedimento,
                dataHoraFormatada,
                agendamento.getPrioridade().toString(),
                agendamento.getCpfPaciente()
        );
    }

    private void validarHorarioProcedimento(LocalDateTime horarioConsulta) {
        if (horarioConsulta.getMinute() % 10 != 0) {
            throw new BadRequestException("O horário da consulta deve ser em intervalos de 10 minutos.");
        }
    }
}
