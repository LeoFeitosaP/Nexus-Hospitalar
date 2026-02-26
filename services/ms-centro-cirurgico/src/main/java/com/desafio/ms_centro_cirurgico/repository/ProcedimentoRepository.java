package com.desafio.ms_centro_cirurgico.repository;

import com.desafio.ms_centro_cirurgico.domain.entity.Procedimento;
import com.desafio.ms_centro_cirurgico.domain.enums.ComplexidadeEnum;
import com.desafio.ms_centro_cirurgico.domain.enums.TipoEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProcedimentoRepository extends JpaRepository<Procedimento, UUID> {

    Procedimento findByNome(String nome);
    List<Procedimento> findAllByTipo(TipoEnum tipo);
    List<Procedimento> findAllByComplexidade(ComplexidadeEnum complexidadeEnum);
}
