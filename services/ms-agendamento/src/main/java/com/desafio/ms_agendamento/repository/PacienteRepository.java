package com.desafio.ms_agendamento.repository;

import com.desafio.ms_agendamento.domain.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PacienteRepository extends JpaRepository<Paciente, UUID> {
    Paciente findByCpf(String cpf);
}
