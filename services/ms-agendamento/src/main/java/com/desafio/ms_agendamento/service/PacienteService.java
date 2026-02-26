package com.desafio.ms_agendamento.service;

import com.desafio.ms_agendamento.domain.dto.request.paciente.AtualizarPacienteRequestDto;
import com.desafio.ms_agendamento.domain.dto.response.paciente.PacienteResponseDto;
import com.desafio.ms_agendamento.domain.entity.Paciente;
import com.desafio.ms_agendamento.infrastructure.exception.model.NotFoundException;
import com.desafio.ms_agendamento.mapper.PacienteMapper;
import com.desafio.ms_agendamento.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    public PacienteResponseDto buscarPacientePorCpf(String cpf) {
        validarExistenciaPaciente(cpf);
        return PacienteMapper.converterParaDto(pacienteRepository.findByCpf(cpf));
    }

    public List<PacienteResponseDto> listarPacientes() {
        List<Paciente> pacientes = pacienteRepository.findAll();
        return pacientes.stream().map(PacienteMapper::converterParaDto).toList();
    }

    public PacienteResponseDto atualizarPaciente(String cpf, AtualizarPacienteRequestDto dto) {
        var paciente = validarExistenciaPaciente(cpf);

        var pacienteAtualizado = Paciente.builder()
                .idPaciente(paciente.getIdPaciente())
                .nome(dto.nome() != null ? dto.nome() : paciente.getNome())
                .cpf(paciente.getCpf())
                .email(dto.email() != null ? dto.email() : paciente.getEmail())
                .idade(dto.idade() != null ? dto.idade() : paciente.getIdade())
                .sexo(dto.sexo() != null ? dto.sexo() : paciente.getSexo())
                .build();

        pacienteRepository.save(pacienteAtualizado);
        return PacienteMapper.converterParaDto(pacienteAtualizado);
    }

    public void deletarPaciente(String cpf) {
        var paciente = validarExistenciaPaciente(cpf);
        pacienteRepository.delete(paciente);
    }

    private Paciente validarExistenciaPaciente(String cpf) {
        var paciente = pacienteRepository.findByCpf(cpf);
        if (paciente == null) {
            throw new NotFoundException("Paciente não encontrado");
        }
        return paciente;
    }

}
