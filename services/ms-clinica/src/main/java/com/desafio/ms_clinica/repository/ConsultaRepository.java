package com.desafio.ms_clinica.repository;

import com.desafio.ms_clinica.domain.entity.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ConsultaRepository extends JpaRepository<Consulta, UUID> {

    boolean existsByHorarioConsultaAndCpfPaciente(LocalDateTime horarioConsulta, String cpfPaciente);
    boolean existsByHorarioConsultaAndIdMedico(LocalDateTime horarioConsulta, UUID idMedico);

    Consulta findByHorarioConsultaAndCpfPaciente(LocalDateTime horarioConsulta, String cpfPaciente);
}
