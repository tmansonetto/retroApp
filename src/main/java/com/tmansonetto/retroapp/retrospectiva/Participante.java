package com.tmansonetto.retroapp.retrospectiva;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade JPA que representa um <b>participante</b> de uma retrospectiva.
 *
 * <p>Para que serve: cada instância corresponde a uma linha da tabela {@code participante} (criada na
 * migration V5). O participante é <i>anônimo</i>: não há login nem cadastro. Ele é criado automaticamente
 * na primeira ação feita pelo link de acesso (hoje, ao adicionar o primeiro cartão) e, a partir daí, é
 * reconhecido pelo {@code identificadorSecreto}, que o cliente guarda e reenvia no cabeçalho
 * {@code X-Participante-Token}.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>Pertence a uma {@link Retrospectiva} (relação muitos-para-um, unidirecional, como na {@link Coluna}).
 *       O mesmo navegador em outra retrospectiva vira outro participante;</li>
 *   <li>É criado e localizado pelo {@link CartaoService#criar}, por meio do {@link ParticipanteRepository};</li>
 *   <li>Cada {@link Cartao} aponta para o participante que o escreveu;</li>
 *   <li>O {@link CartaoCriadoResponse} devolve o {@code identificadorSecreto} ao cliente, com o nome
 *       {@code tokenParticipante}.</li>
 * </ul></p>
 *
 * <p>O único dado que pode mudar depois da criação é o apelido, pelo método {@link #alterarApelido}.</p>
 */
@Entity
@Table(name="participante")
public class Participante {

    // Chave primária gerada pelo banco ("GENERATED ALWAYS AS IDENTITY" na migration V5).
    // É um identificador interno: nunca é exposto na API.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Retrospectiva da qual a pessoa participa, gravada na chave estrangeira "retrospectiva_id".
    // LAZY: a retrospectiva só é buscada no banco se for usada. No banco, ON DELETE CASCADE
    // apaga os participantes junto com a retrospectiva.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="retrospectiva_id",nullable = false)
    private Retrospectiva retrospectiva;

    // "Senha" do participante: UUID aleatório que o cliente envia no cabeçalho X-Participante-Token
    // para ser reconhecido nas próximas ações. Funciona como o codigoAcesso da Retrospectiva:
    // difícil de adivinhar e nunca alterado (updatable = false).
    // unique = true: espelha a constraint uk_participante_identificador_secreto (migration V5).
    @Column(name="identificador_secreto",nullable = false,unique = true,updatable = false)
    private UUID identificadorSecreto;

    // Nome opcional escolhido pelo participante (null = anônimo). Limite de 30 caracteres, igual ao banco.
    @Column(length = 30)
    private String apelido;

    // Momento em que o participante foi criado (primeira ação pelo link).
    @Column(name="data_criacao",nullable = false,updatable = false)
    private Instant dataCriacao;

    /**
     * Construtor vazio exigido pelo JPA. É {@code protected} para que o código da aplicação
     * não crie participantes "vazios" por engano.
     */
    protected Participante() {
    }

    /**
     * Construtor usado pela aplicação para criar um participante novo.
     *
     * <p>O identificador secreto e a data de criação são definidos aqui, e não por quem chama: assim todo
     * participante já nasce com um token válido.</p>
     *
     * @param retrospectiva retrospectiva da qual a pessoa participa (já salva no banco, com id)
     * @param apelido       nome opcional; pode ser {@code null}
     */
    public Participante(Retrospectiva retrospectiva,String apelido) {
        this.retrospectiva = retrospectiva;
        // UUID aleatório (versão 4), praticamente impossível de adivinhar.
        this.identificadorSecreto = UUID.randomUUID();
        this.apelido = apelido;
        this.dataCriacao = Instant.now();
    }

    /**
     * Troca o apelido do participante.
     *
     * <p>Chamado pelo {@link CartaoService} quando um participante já conhecido envia um novo apelido.
     * Não precisa de {@code save()}: a alteração é gravada no commit da transação (<i>dirty checking</i>).</p>
     */
    public void alterarApelido(String apelido) {
        this.apelido = apelido;
    }

    // ---- Getters: usados pelos DTOs de resposta e pelos testes ----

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
