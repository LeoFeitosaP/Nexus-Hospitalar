package com.desafio.ms_centro_cirurgico.domain.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProcedimentoResponseDto(
        @Schema(description = "Nome do procedimento", example = "Consulta de rotina", requiredMode = Schema.RequiredMode.REQUIRED)
        String nome,
        @Schema(description = "Descrição do procedimento", example = "Consulta para avaliação geral da saúde do paciente", requiredMode = Schema.RequiredMode.REQUIRED)
        String Descricao,
        @Schema(description = "Tipo do procedimento", example = "EXAME", requiredMode = Schema.RequiredMode.REQUIRED)
        String tipo,
        @Schema(description = "Complexidade do procedimento", example = "BAIXA", requiredMode = Schema.RequiredMode.REQUIRED)
        String complexidade) {
}
