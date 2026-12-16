package com.tmansonetto.retroapp.retrospectiva;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.OffsetDateTime;

@Entity
@Table(name="cartao")
public class Cartao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="coluna_id",nullable = false)
    private Coluna coluna;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="participante_id",nullable = false)
    private Participante participante;

    @Column(nullable = false,length = 300)
    private String texto;

    @Column(name="data_criacao",nullable = false,updatable = false)
    private Instant dataCriacao;

    protected Cartao() {
    }

    public Cartao(Coluna coluna, Participante participante, String texto) {
        this.coluna = coluna;
        this.participante = participante;
        this.texto = texto;
        this.dataCriacao = Instant.now();
    }

    public Integer getId() {
        return id;
    }

    public Coluna getColuna() {
        return coluna;
    }

    public Participante getParticipante() {
        return participante;
    }

    public String getTexto() {
        return texto;
    }

    public Instant getDataCriacao() {
        return dataCriacao;
    }
}
