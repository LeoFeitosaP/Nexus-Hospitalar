package com.desafio.ms_centro_cirurgico.domain.entity;

import com.desafio.ms_centro_cirurgico.domain.enums.ComplexidadeEnum;
import com.desafio.ms_centro_cirurgico.domain.enums.TipoEnum;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Procedimento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idProcedimento;

    private String nome;
    private String descricao;
    @Enumerated(EnumType.STRING)
    private TipoEnum tipo;
    @Enumerated(EnumType.STRING)
    private ComplexidadeEnum complexidade;


    public Procedimento(String nome, String descricao, TipoEnum tipo, ComplexidadeEnum complexidade) {
        this.nome = nome;
        this.descricao = descricao;
        this.tipo = tipo;
        this.complexidade = complexidade;
    }
}
