package com.desafio.ms_clinica.domain.entity;

import com.desafio.ms_clinica.domain.enums.EspecialidadeEnum;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Medico {

    @Id
    private UUID idMedico;

    private String nome;
    private String cpf;
    private String crm;
    private String email;
    @Enumerated(EnumType.STRING)
    private EspecialidadeEnum especialidade;

    public Medico(String nome, String cpf, String crm, String email, EspecialidadeEnum especialidade) {
        this.nome = nome;
        this.cpf = cpf;
        this.crm = crm;
        this.email = email;
        this.especialidade = especialidade;
    }
}
