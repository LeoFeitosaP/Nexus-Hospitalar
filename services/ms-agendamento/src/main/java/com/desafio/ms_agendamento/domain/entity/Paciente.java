package com.desafio.ms_agendamento.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paciente {

    @Id
    private UUID idPaciente;

    private String nome;
    private String cpf;
    private String email;
    private int idade;
    private String sexo;


    public Paciente(String nome, String cpf, String email, int idade, String sexo) {
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.idade = idade;
        this.sexo = sexo;
    }
}
