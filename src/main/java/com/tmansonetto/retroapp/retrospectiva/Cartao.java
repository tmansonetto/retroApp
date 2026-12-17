package com.tmansonetto.retroapp.retrospectiva;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Entidade JPA que representa um <b>cartão</b>: a anotação que um participante escreve em uma coluna
 * do quadro (ex.: "Entregamos no prazo" na coluna "O que foi bem").
 *
 * <p>Para que serve: cada instância corresponde a uma linha da tabela {@code cartao} (criada na migration V5).</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>Pertence a uma {@link Coluna} e foi escrito por um {@link Participante} (duas relações
 *       muitos-para-um, unidirecionais). A retrospectiva do cartão é obtida pela coluna;</li>
 *   <li>É criado pelo {@link CartaoService#criar}, que antes confere se a coluna pertence à retrospectiva
 *       do link de acesso;</li>
 *   <li>{@link CartaoRepository} grava e busca objetos desta classe no banco;</li>
 *   <li>O {@link CartaoCriadoResponse} copia dele os campos devolvidos na API.</li>
 * </ul></p>
 *
 * <p>Assim como a {@link Coluna}, não tem setters: por enquanto, depois de criado, o cartão não muda.</p>
 */
@Entity
@Table(name="cartao")
public class Cartao {
    // Chave primária gerada pelo banco ("GENERATED ALWAYS AS IDENTITY" na migration V5).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Coluna em que o cartão foi colocado, gravada na chave estrangeira "coluna_id".
    // LAZY: a coluna só é buscada no banco se for usada. No banco, ON DELETE CASCADE apaga os
    // cartões junto com a coluna (e, portanto, junto com a retrospectiva).
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="coluna_id",nullable = false)
    private Coluna coluna;

    // Autor do cartão, gravado na chave estrangeira "participante_id".
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="participante_id",nullable = false)
    private Participante participante;

    // Conteúdo do cartão (mesmo limite de 300 caracteres da migration V5 e do CriarCartaoRequest).
    @Column(nullable = false,length = 300)
    private String texto;

    // Momento em que o cartão foi criado. updatable = false: nunca entra em um UPDATE.
    @Column(name="data_criacao",nullable = false,updatable = false)
    private Instant dataCriacao;

    /**
     * Construtor vazio exigido pelo JPA. É {@code protected} para que o código da aplicação
     * não crie cartões "vazios" por engano.
     */
    protected Cartao() {
    }

    /**
     * Construtor usado pela aplicação para criar um cartão novo. A data de criação é definida aqui.
     *
     * @param coluna       coluna em que o cartão será colocado (já validada pelo service)
     * @param participante autor do cartão (já salvo no banco, com id)
     * @param texto        conteúdo do cartão
     */
    public Cartao(Coluna coluna, Participante participante, String texto) {
        this.coluna = coluna;
        this.participante = participante;
        this.texto = texto;
        this.dataCriacao = Instant.now();
    }

    // ---- Getters: usados pelo DTO de resposta e pelos testes ----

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
