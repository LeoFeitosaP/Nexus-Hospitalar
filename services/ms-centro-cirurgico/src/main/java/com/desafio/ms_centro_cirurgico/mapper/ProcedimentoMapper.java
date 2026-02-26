package com.desafio.ms_centro_cirurgico.mapper;

import com.desafio.ms_centro_cirurgico.domain.dto.request.ProcedimentoRequestDto;
import com.desafio.ms_centro_cirurgico.domain.dto.response.ProcedimentoResponseDto;
import com.desafio.ms_centro_cirurgico.domain.entity.Procedimento;
import com.desafio.ms_centro_cirurgico.domain.enums.ComplexidadeEnum;
import com.desafio.ms_centro_cirurgico.domain.enums.TipoEnum;

public class ProcedimentoMapper {

    public static Procedimento converterParaProcedimento(ProcedimentoRequestDto dto) {
        return new Procedimento(
          dto.nome(),
          dto.descricao(),
          TipoEnum.valueOf(dto.tipo()),
          ComplexidadeEnum.valueOf(dto.complexidade())
        );
    }

    public static ProcedimentoResponseDto converterParaDto(Procedimento procedimento) {
        return new ProcedimentoResponseDto(
                procedimento.getNome(),
                procedimento.getDescricao(),
                String.valueOf(procedimento.getTipo()),
                String.valueOf(procedimento.getComplexidade())
        );
    }
}
