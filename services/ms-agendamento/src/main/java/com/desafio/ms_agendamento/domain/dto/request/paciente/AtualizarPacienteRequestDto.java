package com.desafio.ms_agendamento.domain.dto.request.paciente;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record AtualizarPacienteRequestDto(
        @Schema(description = "Nome completo do paciente", example = "Leonardo Feitosa Peres")
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @Pattern(regexp = "[a-zA-ZÀ-ý ]+", message = "O nome deve conter apenas letras e espaços")
        String nome,

        @Schema(description = "Email do paciente", example = "leonardo@gmail.com")
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @Email(message = "Insira um email válido")
        String email,

        @Schema(description = "Idade do paciente", example = "18")
        @NotNull(message = "Todos os campos devem ser preenchidos")
        @Min(value = 1, message = "A idade deve ser maior que 0")
        Integer idade,

        @Schema(description = "Sexo do paciente", example = "M")
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @Pattern(regexp = "M|F|Outro", message = "Sexo deve ser 'M', 'F' ou 'Outro'")
        String sexo) {
}
