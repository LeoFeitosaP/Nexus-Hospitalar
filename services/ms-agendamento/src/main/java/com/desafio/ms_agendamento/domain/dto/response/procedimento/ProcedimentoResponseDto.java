package com.desafio.ms_agendamento.domain.dto.response.procedimento;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProcedimentoResponseDto(
        @Schema(description = "Mensagem com as informações do procedimento agendado", example = "Procedimento agendado com sucesso", requiredMode = Schema.RequiredMode.REQUIRED)
        String mensagem,
        @Schema(description = "Código do procedimento agendado", example = "p1234567-89ab-cdef-0123-456789abcdef", requiredMode = Schema.RequiredMode.REQUIRED)
        String codigo) {
}
