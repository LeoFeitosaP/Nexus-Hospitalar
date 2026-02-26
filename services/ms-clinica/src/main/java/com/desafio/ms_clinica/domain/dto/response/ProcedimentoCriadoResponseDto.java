package com.desafio.ms_clinica.domain.dto.response;

import java.util.UUID;

public record ProcedimentoCriadoResponseDto(String mensagem, UUID codigoProcedimento) {
}
