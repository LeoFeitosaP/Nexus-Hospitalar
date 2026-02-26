package com.desafio.ms_clinica.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDateTime;

public record RemarcarConsultaRequestDto(
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @CPF(message = "O CPF inserido é inválido")
        String cpf,

        @NotBlank(message = "Todos os campos devem ser preenchidos")
        String codigo,

        @NotNull(message = "Todos os campos devem ser preenchidos")
        @JsonFormat(pattern = "HH:mm dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "America/Sao_Paulo")
        @FutureOrPresent(message = "A data deve ser atual ou futura")
        LocalDateTime horarioProcedimento) {
}
