package com.desafio.ms_clinica.domain.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.br.CPF;

public record  RegistrarMedicoRequestDto(
        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @Pattern(regexp = "[a-zA-ZÀ-ÿ ']+", message = "Nome deve conter apenas letras e espaços")
        String nome,

        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @Pattern(regexp = "[a-zA-ZÀ-ÿ ']+", message = "Nome deve conter apenas letras e espaços")
        String sobrenome,

        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @CPF(message = "O CPF inserido é inválido")
        String cpf,

        @NotBlank(message = "Todos os campos devem ser preenchidos")
        String senha,

        @NotBlank(message = "Todos os campos devem ser preenchidos")
        String crm,

        @NotBlank(message = "Todos os campos devem ser preenchidos")
        @Email(message = "Insira um email válido")
        String email,

        @NotBlank(message = "Todos os campos devem ser preenchidos")
        String especialidade
) {
}
