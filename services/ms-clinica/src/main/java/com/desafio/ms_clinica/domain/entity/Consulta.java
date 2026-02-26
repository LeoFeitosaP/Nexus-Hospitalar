package com.desafio.ms_clinica.domain.entity;

import com.desafio.ms_clinica.domain.enums.StatusContultaEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idConsulta;

    private String nomePaciente;
    private String cpfPaciente;
    private LocalDateTime horarioConsulta;
    private UUID idMedico;
    @Enumerated(EnumType.STRING)
    private StatusContultaEnum statusConsulta;

    public Consulta(String nomePaciente, String cpfPaciente, LocalDateTime horarioConsulta, UUID idMedico) {
        this.nomePaciente = nomePaciente;
        this.cpfPaciente = cpfPaciente;
        this.horarioConsulta = horarioConsulta;
        this.idMedico = idMedico;
    }
}
