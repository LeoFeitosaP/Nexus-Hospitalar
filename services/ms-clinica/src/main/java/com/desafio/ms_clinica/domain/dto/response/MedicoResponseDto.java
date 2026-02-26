package com.desafio.ms_clinica.domain.dto.response;

import java.util.UUID;

public record MedicoResponseDto(UUID idMedico, String nome, String cpf, String especialidade) {
}
