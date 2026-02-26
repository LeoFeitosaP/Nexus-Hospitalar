package com.desafio.ms_centro_cirurgico.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDateTime;
import java.util.UUID;

public record MarcarProcedimentoRequestDto(
        @Schema(description = "CPF do paciente", example = "123.456.789-00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @CPF(message = "O CPF informado é inválido")
        String cpf,

        @Schema(description = "Código do procedimento a ser agendado", example = "550e8400-e29b-41d4-a716-446655440000", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Todos os campos devem ser preenchidos")
        UUID codigo,

        @Schema(description = "Data e hora do procedimento no formato HH:mm dd/MM/yyyy", example = "14:30 25/12/2025", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Todos os campos devem ser preenchidos")
        @JsonFormat(pattern = "HH:mm dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "America/Sao_Paulo")
        @FutureOrPresent(message = "A data deve ser atual ou futura")
        LocalDateTime horarioProcedimento) {
}
