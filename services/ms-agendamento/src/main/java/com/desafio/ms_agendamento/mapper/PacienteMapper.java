package com.desafio.ms_agendamento.mapper;

import com.desafio.ms_agendamento.domain.dto.request.paciente.PacienteRequestDto;
import com.desafio.ms_agendamento.domain.dto.response.paciente.PacienteResponseDto;
import com.desafio.ms_agendamento.domain.entity.Paciente;

public class PacienteMapper {

    public static Paciente converterParaPaciente(PacienteRequestDto dto) {
        return new Paciente(
                dto.nome(),
                dto.cpf(),
                dto.email(),
                dto.idade(),
                dto.sexo()
        );
    }

    public static PacienteResponseDto converterParaDto(Paciente paciente) {
        return new PacienteResponseDto(
                paciente.getIdPaciente(),
                paciente.getNome(),
                paciente.getEmail()
        );
    }
}
