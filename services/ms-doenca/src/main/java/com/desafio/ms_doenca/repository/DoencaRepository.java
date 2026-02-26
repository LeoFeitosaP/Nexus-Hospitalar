package com.desafio.ms_doenca.repository;

import com.desafio.ms_doenca.domain.entity.Doenca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface DoencaRepository extends JpaRepository<Doenca, UUID> {


    Doenca findByNomeDoenca(String nomeDoenca);

    @Query("""
           SELECT d
           FROM Doenca d
           JOIN d.sintomas s
           WHERE s.idSintoma IN :ids
           GROUP BY d
           HAVING COUNT(DISTINCT s.idSintoma) = :count
           """)
    List<Doenca> findDoencasWithAllSintomas(@Param("ids") List<UUID> ids, @Param("count") long count);

}
