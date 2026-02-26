package com.desafio.ms_centro_cirurgico.repository;

import com.desafio.ms_centro_cirurgico.domain.entity.ProcedimentoMarcado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface ProcedimentoMarcadoRepository extends JpaRepository<ProcedimentoMarcado, UUID> {
    boolean existsByCpfPacienteAndHorarioProcedimento(String cpfPaciente, LocalDateTime horarioProcedimento);
    boolean existsByIdProcedimentoAndHorarioProcedimento(UUID idProcedimento, LocalDateTime horarioProcedimento);

    Optional<ProcedimentoMarcado> findByIdProcedimentoAndHorarioProcedimento(UUID idProcedimento, LocalDateTime horarioProcedimento);
}
