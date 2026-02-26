package com.desafio.ms_doenca.repository;

import com.desafio.ms_doenca.domain.entity.Sintoma;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SintomaRepository extends JpaRepository<Sintoma, UUID> {

    Sintoma findByNomeSintoma(String nomeSintoma);
}
