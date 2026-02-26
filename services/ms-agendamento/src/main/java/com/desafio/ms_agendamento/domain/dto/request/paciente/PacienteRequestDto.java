package com.desafio.ms_agendamento.domain.dto.request.paciente;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.br.CPF;

public record PacienteRequestDto(
        @Schema(description = "Nome do paciente", example = "Leonardo", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @Pattern(regexp = "[a-zA-ZÀ-ý ]+", message = "O nome deve conter apenas letras e espaços")
        String nome,

        @Schema(description = "Sobrenome do paciente", example = "Peres", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @Pattern(regexp = "[a-zA-ZÀ-ý ]+", message = "O nome deve conter apenas letras e espaços")
        String sobrenome,

        @Schema(description = "CPF do paciente", example = "123.456.789-00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @CPF(message = "Insira um CPF válido")
        String cpf,

        @Schema(description = "Email do paciente", example = "leonardo@gmail.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @Email(message = "Insira um email válido")
        String email,

        @Schema(description = "Idade do paciente", example = "18", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Todos os campos devem ser preenchidos")
        @Min(value = 1, message = "A idade deve ser maior que 0")
        Integer idade,

        @Schema(description = "Sexo do paciente", example = "M", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Insira o sexo do paciente")
        @Pattern(regexp = "M|F|Outro", message = "O sexo deve ser 'M', 'F' ou 'Outro']")
        String sexo,

        @Schema(description = "Senha do paciente", example = "senhaSegura123", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        String senha
) {
}
