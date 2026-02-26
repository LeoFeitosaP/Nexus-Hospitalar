package com.desafio.ms_agendamento.domain.dto.event;

import java.time.LocalDateTime;

public record ProcedimentoCriadoEventDto(String nomePaciente, String cpfPaciente, LocalDateTime horarioProcedimento, String nomeProcedimento) {
}
