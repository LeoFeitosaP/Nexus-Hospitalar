package com.desafio.ms_agendamento.domain.dto.response.procedimento;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProcedimentoMarcadoResponseDto(
        @Schema(description = "Identificador único do procedimento marcado", example = "p1234567-89ab-cdef-0123-456789abcdef", requiredMode = Schema.RequiredMode.REQUIRED)
        String idProcedimentoMarcado,
        @Schema(description = "Nome do procedimento marcado", example = "Exame de Sangue", requiredMode = Schema.RequiredMode.REQUIRED)
        String nomeProcedimento,
        @Schema(description = "Data e hora agendada para o procedimento no formato HH:mm dd/MM/yyyy", example = "10:00 15/08/2025", requiredMode = Schema.RequiredMode.REQUIRED)
        String dataHoraAgendada,
        @Schema(description = "Prioridade do procedimento marcado", example = "Baixa", requiredMode = Schema.RequiredMode.REQUIRED)
        String Prioridade,
        @Schema(description = "CPF do paciente associado ao procedimento", example = "123.456.789-00", requiredMode = Schema.RequiredMode.REQUIRED)
        String cpfPaciente) {
}
