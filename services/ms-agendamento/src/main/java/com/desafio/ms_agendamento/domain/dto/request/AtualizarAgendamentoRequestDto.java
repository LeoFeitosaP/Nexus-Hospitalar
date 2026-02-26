package com.desafio.ms_agendamento.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDateTime;

public record AtualizarAgendamentoRequestDto(
        @Schema(description = "CPF do paciente", example = "123.456.789-00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @CPF(message = "insira um CPF válido")
        String cpf,

        @Schema(description = "Código do procedimento a ser agendado", example = "PROC12345", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        String codigo,

        @Schema(description = "Data e hora do procedimento no formato HH:mm dd/MM/yyyy", example = "14:30 25/12/2025", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Todos os campos devem ser preenchidos")
        @JsonFormat(pattern = "HH:mm dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "America/Sao_Paulo")
        @FutureOrPresent(message = "A data deve ser atual ou futura")
        LocalDateTime horarioProcedimento
) {
}
