package com.desafio.ms_centro_cirurgico.domain.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ProcedimentoRequestDto(
        @Schema(description = "Nome do procedimento", example = "Consulta de rotina", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        String nome,

        @Schema(description = "Descrição do procedimento", example = "Consulta para avaliação geral do paciente", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        String descricao,

        @Schema(description = "Tipo do procedimento", example = "EXAME", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @Pattern(regexp = "CIRURGIA|EXAME", message = "O tipo do procedimento deve ser cirurgia ou exame")
        String tipo,

        @Schema(description = "Complexidade do procedimento", example = "BAIXA", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @Pattern(regexp = "BAIXA|MEDIA|ALTA", message = "Complexidade deve ser BAIXA, MEDIA ou ALTA")
        String complexidade) {
}
