package com.tmansonetto.retroapp.retrospectiva;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="participante")
public class Participante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="retrospectiva_id",nullable = false)
    private Retrospectiva retrospectiva;

    @Column(name="identificador_secreto",nullable = false,unique = true,updatable = false)
    private UUID identificadorSecreto;

    @Column(length = 30)
    private String apelido;

    @Column(name="data_criacao",nullable = false,updatable = false)
    private Instant dataCriacao;

    protected Participante() {
    }

    public Participante(Retrospectiva retrospectiva,String apelido) {
        this.retrospectiva = retrospectiva;
        this.identificadorSecreto = UUID.randomUUID();
        this.apelido = apelido;
        this.dataCriacao = Instant.now();
    }

    public void alterarApelido(String apelido) {
        this.apelido = apelido;
    }

    public Integer getId() {
        return id;
    }

    public Retrospectiva getRetrospectiva() {
        return retrospectiva;
    }

    public UUID getIdentificadorSecreto() {
        return identificadorSecreto;
    }

    public String getApelido() {
        return apelido;
    }

    public Instant getDataCriacao() {
        return dataCriacao;
    }
}
