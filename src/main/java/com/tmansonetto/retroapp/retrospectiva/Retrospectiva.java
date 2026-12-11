package com.tmansonetto.retroapp.retrospectiva;

import com.tmansonetto.retroapp.exception.RetrospectivaEncerradaException;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "retrospectiva")
public class Retrospectiva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = true, length = 500)
    private String descricao;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private RetrospectivaStatus status;

    @Column(nullable = false)
    private Instant dataCriacao;

    @Column(nullable = true)
    private Instant dataEncerramento;

    public Retrospectiva(String titulo, String descricao) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.status = RetrospectivaStatus.ABERTA;
        this.dataCriacao = Instant.now();
    }

    protected Retrospectiva() {
    }

    public Instant getDataEncerramento() {
        return dataEncerramento;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public RetrospectivaStatus getStatus() {
        return status;
    }

    public Instant getDataCriacao() {
        return dataCriacao;
    }

    public Integer getId() {
        return id;
    }

    public void encerrar() {
        if (this.status == RetrospectivaStatus.ENCERRADA) {
            throw new RetrospectivaEncerradaException(id);
        }
        this.status = RetrospectivaStatus.ENCERRADA;
        this.dataEncerramento = Instant.now();

    }


}
