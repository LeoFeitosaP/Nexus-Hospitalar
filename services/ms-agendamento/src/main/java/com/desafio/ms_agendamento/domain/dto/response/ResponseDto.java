package com.desafio.ms_agendamento.domain.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ResponseDto(
        @Schema(description = "Mensagem de resposta", example = "Operação realizada com sucesso", requiredMode = Schema.RequiredMode.REQUIRED)
        String mensagem
) {
}
