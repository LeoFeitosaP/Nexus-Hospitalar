package com.desafio.ms_clinica.domain.dto.response;

public record ConsultaResponseDto(String idConsulta, String nomeMedico, String nomePaciente, String cpfPaciente,
                                  String dataConsulta) {
}
