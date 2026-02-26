package com.desafio.ms_doenca.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Doenca {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idDoenca;

    private String nomeDoenca;

    @ManyToMany
    @JoinTable(
            name = ("doenca_sintoma"),
            joinColumns = @JoinColumn(name = "doenca_id"),
            inverseJoinColumns = @JoinColumn(name = "sintoma_id")
    )
    private List<Sintoma> sintomas;

    private String prioridade;

    @ElementCollection
    @CollectionTable(
            name = "doencas_exames_sugeridos",
            joinColumns = @JoinColumn(name = "doenca_id")
    )
    private List<UUID> examesSugeridosId;

    public Doenca(String nomeDoenca, String prioridade) {
        this.nomeDoenca = nomeDoenca;
        this.prioridade = prioridade;
    }
}
