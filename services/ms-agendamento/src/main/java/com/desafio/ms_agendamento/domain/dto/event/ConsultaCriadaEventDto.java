package com.desafio.ms_agendamento.domain.dto.event;

import java.time.LocalDateTime;

public record ConsultaCriadaEventDto(String nomePaciente, String cpfPaciente, LocalDateTime horarioConsulta, String idMedico) {
}
