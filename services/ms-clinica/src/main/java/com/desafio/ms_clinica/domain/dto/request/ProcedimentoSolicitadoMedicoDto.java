package com.desafio.ms_clinica.domain.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.br.CPF;

import java.util.UUID;

public record ProcedimentoSolicitadoMedicoDto(
        @NotBlank(message = "Todos os campos sao obrigatorios")
        @Pattern(regexp = "[a-zA-ZÀ-ý ]+", message = "O nome deve conter apenas letras e espaços")
        String nomePaciente,

        @NotBlank(message = "Todos os campos sao obrigatorios")
        @CPF(message = "Insira um CPF valido")
        String cpfPaciente,

        @NotNull(message = "Todos os campos sao obrigatorios")
        UUID idProcedimento,

        @NotBlank(message = "Todos os campos sao obrigatorios")
        String prioridade) {
}
