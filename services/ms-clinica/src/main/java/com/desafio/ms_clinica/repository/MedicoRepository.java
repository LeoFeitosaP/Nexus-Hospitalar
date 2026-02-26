package com.desafio.ms_clinica.repository;

import com.desafio.ms_clinica.domain.entity.Medico;
import com.desafio.ms_clinica.domain.enums.EspecialidadeEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MedicoRepository extends JpaRepository<Medico, UUID> {

    Medico findByCpf(String cpf);
    List<Medico> findAllByEspecialidade(EspecialidadeEnum especialidade);
}
