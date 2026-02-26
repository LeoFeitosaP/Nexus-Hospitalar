package com.desafio.ms_centro_cirurgico.domain.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record ProcedimentoMarcadoResponseDto(
        @Schema(description = "ID do procedimento marcado", example = "550e8400-e29b-41d4-a716-446655440000", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID idProcedimentoMarcado,
        @Schema(description = "Nome do procedimento marcado", example = "Cirurgia de Apêndice", requiredMode = Schema.RequiredMode.REQUIRED)
        String nomeProcedimento,
        @Schema(description = "Data e hora agendada para o procedimento no formato HH:mm dd/MM/yyyy", example = "10:00 15/08/2025", requiredMode = Schema.RequiredMode.REQUIRED)
        String dataHoraAgendada,
        @Schema(description = "Prioridade do procedimento marcado", example = "ALTA", requiredMode = Schema.RequiredMode.REQUIRED)
        String Prioridade,
        @Schema(description = "CPF do paciente associado ao procedimento marcado", example = "123.456.789-00", requiredMode = Schema.RequiredMode.REQUIRED)
        String cpfPaciente) {
}
