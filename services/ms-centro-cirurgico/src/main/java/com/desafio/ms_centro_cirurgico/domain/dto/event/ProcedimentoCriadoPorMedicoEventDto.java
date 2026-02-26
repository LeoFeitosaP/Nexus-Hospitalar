package com.desafio.ms_centro_cirurgico.domain.dto.event;

import java.util.UUID;

public record ProcedimentoCriadoPorMedicoEventDto(String nomePaciente, String cpfPaciente, UUID idProcedimento, String prioridade) {
}
