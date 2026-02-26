package com.desafio.ms_clinica.service;

import com.desafio.ms_clinica.domain.dto.event.ConsultaCriadaEventDto;
import com.desafio.ms_clinica.domain.dto.event.ListenerResponseDto;
import com.desafio.ms_clinica.domain.dto.request.AtenderConsultaCodigoRequestDto;
import com.desafio.ms_clinica.domain.dto.request.AtenderConsultaHorarioRequestDto;
import com.desafio.ms_clinica.domain.dto.request.ProcedimentoSolicitadoMedicoDto;
import com.desafio.ms_clinica.domain.dto.request.RemarcarConsultaRequestDto;
import com.desafio.ms_clinica.domain.dto.response.ConsultaResponseDto;
import com.desafio.ms_clinica.domain.dto.response.DiagnosticoResponseDto;
import com.desafio.ms_clinica.domain.dto.response.ProcedimentoCriadoResponseDto;
import com.desafio.ms_clinica.domain.dto.response.ResponseDto;
import com.desafio.ms_clinica.domain.entity.Consulta;
import com.desafio.ms_clinica.domain.enums.StatusContultaEnum;
import com.desafio.ms_clinica.infrastructure.client.DoencaClientService;
import com.desafio.ms_clinica.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_clinica.infrastructure.exception.model.ConflictException;
import com.desafio.ms_clinica.infrastructure.exception.model.NotFoundException;
import com.desafio.ms_clinica.infrastructure.producer.ClinicaProducer;
import com.desafio.ms_clinica.mapper.ConsultasMapper;
import com.desafio.ms_clinica.repository.ConsultaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final MedicoService medicoService;
    private final DoencaClientService doencaClientService;
    private final ClinicaProducer clinicaProducer;
    private final NotificacaoService notificacaoService;

    public ListenerResponseDto criarConsulta(ConsultaCriadaEventDto dto) {
        var consulta = ConsultasMapper.converterParaConsultas(dto);
        consulta.setStatusConsulta(StatusContultaEnum.AGENDADA);
        var consultaSalva = consultaRepository.save(consulta);

        var medico = medicoService.validarExistenciaMedicoPorId(UUID.fromString(dto.idMedico()));

        notificacaoService.notificarAgendamentoConsulta(medico, formatarDataHora(dto.horarioConsulta()), dto.nomePaciente(),
                consultaSalva.getIdConsulta());

        return new ListenerResponseDto(consultaSalva.getIdConsulta(), medico.getNome(), medico.getCrm());
    }

    public ResponseDto verificarConflitoHorarioMedicoSemId(LocalDateTime horarioConsulta, String cpfPaciente, String especialidadeMedica) {
        verificarConflitoHorarioPaciente(horarioConsulta, cpfPaciente);

        var medicosEncontrados = medicoService.listarMedicosPorEspecialidade(especialidadeMedica.toUpperCase());

        var medicoDisponivelResponse = medicosEncontrados.stream()
                .filter(medicoResponse -> {
                    try {
                        UUID idMedico = UUID.fromString(medicoResponse.idMedico());
                        return !consultaRepository.existsByHorarioConsultaAndIdMedico(horarioConsulta, idMedico);
                    } catch (Exception e) {
                        return false;
                    }
                })
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Nenhum médico disponível para a especialidade " + especialidadeMedica + " nesse horário."));

        return new ResponseDto(medicoDisponivelResponse.idMedico());
    }

    public ResponseDto verificarConflitoHorarioMedicoComId(LocalDateTime horarioConsulta, String cpfPaciente, UUID idMedico) {
        var medico = medicoService.validarExistenciaMedicoPorId(idMedico);
        validarHorarioConsulta(horarioConsulta);

        verificarConflitoHorarioPaciente(horarioConsulta, cpfPaciente);
        verificarConflitoHorarioMedicoId(horarioConsulta, idMedico);

        return new ResponseDto(String.valueOf(medico.getEspecialidade()));
    }

    public ConsultaResponseDto buscarConsultaPorId(String idConsulta) {
        var consulta =  validarExistenciaConsulta(idConsulta);
        var nomeMedico = medicoService.validarExistenciaMedicoPorId(consulta.getIdMedico()).getNome();

        return ConsultasMapper.converterParaConsultasResponseDto(consulta, nomeMedico);
    }

    public ConsultaResponseDto remarcarConsulta(RemarcarConsultaRequestDto dto) {
        var consulta = validarExistenciaConsulta(dto.codigo());

        verificarConflitoHorarioPaciente(dto.horarioProcedimento(), consulta.getCpfPaciente());
        verificarConflitoHorarioMedicoId(dto.horarioProcedimento(), consulta.getIdMedico());

        consulta.setHorarioConsulta(dto.horarioProcedimento());
        consultaRepository.save(consulta);

        var medico = medicoService.validarExistenciaMedicoPorId(consulta.getIdMedico());

        notificacaoService.notificarConsultaRemarcada(medico, formatarDataHora(dto.horarioProcedimento()), dto.codigo());

        return ConsultasMapper.converterParaConsultasResponseDto(consulta, medico.getNome());
    }

    public void desmarcarConsulta(String idConsulta) {
        var consulta = validarExistenciaConsulta(idConsulta);
        var medico = medicoService.validarExistenciaMedicoPorId(consulta.getIdMedico());

        consultaRepository.delete(consulta);
        notificacaoService.notificarCancelamentoConsulta(medico, idConsulta);
    }

    public DiagnosticoResponseDto atenderConsultaHorario(AtenderConsultaHorarioRequestDto dto) {
        var consulta = consultaRepository.findByHorarioConsultaAndCpfPaciente(dto.horarioConsulta(), dto.cpfPaciente());
        if(consulta == null) {
            throw new NotFoundException("Consulta não encontrada para o horário e CPF informados.");
        }

        var diagnostico = doencaClientService.buscarDoencasPorSintomas(dto.sintomas());
        consulta.setStatusConsulta(StatusContultaEnum.REALIZADA);

        return new DiagnosticoResponseDto(diagnostico.doencasPossiveis(), diagnostico.idsExames());
    }

    public DiagnosticoResponseDto atenderConsultaCodigo(AtenderConsultaCodigoRequestDto dto) {
        var consulta = consultaRepository.findById(dto.codigoConsulta()).get();
        if(consulta == null) {
            throw new NotFoundException("Consulta não encontrada para o código informado.");
        }

        var diagnostico = doencaClientService.buscarDoencasPorSintomas(dto.sintomas());
        consulta.setStatusConsulta(StatusContultaEnum.REALIZADA);

        return new DiagnosticoResponseDto(diagnostico.doencasPossiveis(), diagnostico.idsExames());
    }

    public ProcedimentoCriadoResponseDto criarProcedimentoParaConsulta(ProcedimentoSolicitadoMedicoDto dto) {
        var id = clinicaProducer.enviarMensagemProcedimentoSolicitadoMedico(dto);
        return new ProcedimentoCriadoResponseDto("Exame registrado sobre o CPF: " + dto.cpfPaciente(), id);
    }

    private void verificarConflitoHorarioPaciente(LocalDateTime horarioConsulta, String cpfPaciente) {
        if (consultaRepository.existsByHorarioConsultaAndCpfPaciente(horarioConsulta, cpfPaciente)) {
            throw new ConflictException("O Paciente já possui uma consulta agendada nesse horário");
        }
    }

    private void verificarConflitoHorarioMedicoId(LocalDateTime horarioConsulta, UUID idMedico) {
        if (consultaRepository.existsByHorarioConsultaAndIdMedico(horarioConsulta, idMedico)) {
            throw new ConflictException("O Médico já possui uma consulta agendada nesse horário");
        }
    }

    private Consulta validarExistenciaConsulta(String idConsulta) {
        var consulta = consultaRepository.findById(UUID.fromString(idConsulta));
        if (consulta.isEmpty()) {
            throw new IllegalArgumentException("Consulta não encontrada");
        }
        return consulta.get();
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
