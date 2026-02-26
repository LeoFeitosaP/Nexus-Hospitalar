package com.desafio.ms_centro_cirurgico.domain.entity;

import com.desafio.ms_centro_cirurgico.domain.enums.PrioridadeEnum;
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
public class ProcedimentoMarcado {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idProcedimentoMarcado;

    private String nomePaciente;
    private String cpfPaciente;
    private LocalDateTime horarioProcedimento;
    private UUID idProcedimento;
    @Enumerated(EnumType.STRING)
    private PrioridadeEnum prioridade;

    public ProcedimentoMarcado(String nomePaciente, String cpfPaciente, LocalDateTime horarioProcedimento) {
        this.nomePaciente = nomePaciente;
        this.cpfPaciente = cpfPaciente;
        this.horarioProcedimento = horarioProcedimento;
    }

    public ProcedimentoMarcado(String nomePaciente, String cpfPaciente, UUID idProcedimento, PrioridadeEnum prioridade) {
        this.nomePaciente = nomePaciente;
        this.cpfPaciente = cpfPaciente;
        this.idProcedimento = idProcedimento;
        this.prioridade = prioridade;
    }
}
