package com.desafio.ms_clinica.mapper;

import com.desafio.ms_clinica.domain.dto.request.RegistrarMedicoRequestDto;
import com.desafio.ms_clinica.domain.dto.response.MedicoResponseDto;
import com.desafio.ms_clinica.domain.entity.Medico;
import com.desafio.ms_clinica.domain.enums.EspecialidadeEnum;

public class MedicoMapper {

    public static Medico converterParaMedico(RegistrarMedicoRequestDto dto) {
        return new Medico(
                dto.nome(),
                dto.cpf(),
                dto.crm(),
                dto.email(),
                EspecialidadeEnum.valueOf(dto.especialidade().toUpperCase())
        );
    }

    public static MedicoResponseDto converterParaMedicoDto(Medico medico) {
        return new MedicoResponseDto(
                medico.getIdMedico(),
                medico.getNome(),
                medico.getCpf(),
                medico.getEspecialidade().toString()
        );
    }
}
