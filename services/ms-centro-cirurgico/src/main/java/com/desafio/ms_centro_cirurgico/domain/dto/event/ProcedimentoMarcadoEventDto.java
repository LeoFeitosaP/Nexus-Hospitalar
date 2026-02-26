package com.desafio.ms_centro_cirurgico.domain.dto.event;

import java.time.LocalDateTime;

public record ProcedimentoMarcadoEventDto(String nomePaciente, String cpfPaciente, LocalDateTime horarioProcedimento, String nomeProcedimento) {
}
