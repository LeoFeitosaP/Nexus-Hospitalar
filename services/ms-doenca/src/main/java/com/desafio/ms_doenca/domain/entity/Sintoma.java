package com.desafio.ms_doenca.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Sintoma {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idSintoma;

    private String nomeSintoma;

    @ManyToMany(mappedBy = "sintomas")
    private List<Doenca> doencas;

    public Sintoma(String nomeSintoma) {
        this.nomeSintoma = nomeSintoma;
    }
}
