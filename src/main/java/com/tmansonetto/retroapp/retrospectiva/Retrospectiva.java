package com.tmansonetto.retroapp.retrospectiva;

import com.tmansonetto.retroapp.exception.RetrospectivaEncerradaException;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade JPA que representa uma <b>retrospectiva</b>, o conceito central do domínio.
 *
 * <p>Para que serve: cada instância corresponde a uma linha da tabela {@code retrospectiva} no PostgreSQL.
 * O Hibernate (implementação do JPA) faz a tradução objeto ⇄ tabela: os campos viram colunas.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>{@link RetrospectivaRepository} salva e busca objetos desta classe no banco;</li>
 *   <li>{@link RetrospectivaService} cria instâncias e chama as regras de negócio (como {@link #encerrar()});</li>
 *   <li>Cada retrospectiva tem várias {@link Coluna}s. Quem aponta para a retrospectiva é a coluna
 *       (campo {@code retrospectiva} da {@code Coluna}); esta classe não guarda a lista de colunas. Para
 *       obtê-las, usa-se o {@link ColunaRepository#findByRetrospectivaIdOrderByOrdem};</li>
 *   <li>Os DTOs de saída ({@link RetrospectivaResponse}, {@link RetrospectivaResumoResponse} e
 *       {@link RetrospectivaAcessoResponse}) copiam dela só os campos que cada rota pode expor. A entidade
 *       nunca é devolvida diretamente na API;</li>
 *   <li>A estrutura da tabela é criada pelas migrations do Flyway ({@code db/migration/V*.sql}). Como
 *       {@code spring.jpa.hibernate.ddl-auto=validate}, se esta classe e a tabela divergirem, a aplicação não sobe.</li>
 * </ul></p>
 *
 * <p>Repare que a classe tem poucos setters: status, datas e código de acesso só mudam pelos métodos
 * de negócio. Isso protege as regras (por exemplo, ninguém consegue "reabrir" a retrospectiva com um
 * simples {@code setStatus}).</p>
 */
@Entity // marca a classe como entidade gerenciada pelo JPA.
@Table(name = "retrospectiva") // nome da tabela no banco.
public class Retrospectiva {
    // Chave primária. IDENTITY = quem gera o valor é o próprio banco
    // (coluna "GENERATED ALWAYS AS IDENTITY" na migration V1). Fica null até o save().
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = true, length = 500)
    private String descricao;

    // EnumType.STRING grava o nome do enum ("ABERTA"/"ENCERRADA") e não a posição (0/1).
    // Assim, reordenar o enum no futuro não corrompe os dados já gravados.
    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private RetrospectivaStatus status;

    // Instant = um ponto exato no tempo (UTC), mapeado para TIMESTAMPTZ no PostgreSQL.
    // O nome da coluna (data_criacao) vem da conversão automática camelCase -> snake_case do Spring.
    @Column(nullable = false)
    private Instant dataCriacao;

    // Fica null enquanto a retrospectiva estiver ABERTA.
    @Column(nullable = true)
    private Instant dataEncerramento;

    // Código público usado no link dos participantes (GET /acesso/{codigoAcesso}).
    // updatable = false: depois de gravado, o Hibernate nunca o inclui em um UPDATE.
    // unique = true: espelha a constraint uk_retrospectiva_codigo_acesso (migration V2).
    @Column(name = "codigo_acesso", nullable = false, unique = true, updatable = false)
    private UUID codigoAcesso;

    // ---- Configurações da retrospectiva (colunas criadas na migration V3) ----

    // Quantos votos cada participante pode distribuir entre os cartões (no banco: >= 1).
    @Column(name = "max_votos_por_participante", nullable = false)
    private int maxVotosPorParticipante;

    // Se true, os cartões ficam escondidos dos outros participantes até serem revelados.
    @Column(name = "cartoes_ocultos", nullable = false)
    private boolean cartoesOcultos;

    // Se true, a votação está liberada. Regra no banco (ck_retrospectiva_votacao_exige_cartoes_revelados):
    // não é permitido votar com os cartões ainda ocultos.
    @Column(name = "votacao_habilitada", nullable = false)
    private boolean votacaoHabilitada;

    // Se true, os participantes conseguem ver quantos votos cada cartão recebeu.
    @Column(name = "contagem_votos_visivel", nullable = false)
    private boolean contagemVotosVisivel;


    /**
     * Construtor usado pela aplicação para criar uma retrospectiva nova.
     *
     * <p>Quem chama informa só o que o usuário escolhe (título, descrição e configurações). O resto
     * é definido aqui, garantindo que toda retrospectiva nasce em um estado válido:
     * status {@code ABERTA}, data de criação = agora e um código de acesso aleatório.</p>
     */
    public Retrospectiva(String titulo, String descricao, int maxVotosPorParticipante, boolean cartoesOcultos, boolean votacaoHabilitada, boolean contagemVotosVisivel) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.maxVotosPorParticipante = maxVotosPorParticipante;
        this.cartoesOcultos = cartoesOcultos;
        this.votacaoHabilitada = votacaoHabilitada;
        this.contagemVotosVisivel = contagemVotosVisivel;
        this.status = RetrospectivaStatus.ABERTA;
        this.dataCriacao = Instant.now();
        // UUID aleatório (versão 4): praticamente impossível de adivinhar, por isso serve de "senha" do link.
        this.codigoAcesso = UUID.randomUUID();
    }

    /**
     * Construtor vazio exigido pelo JPA.
     *
     * <p>O Hibernate o usa para instanciar o objeto ao ler uma linha do banco e, em seguida, preenche os
     * campos. É {@code protected} para que o código da aplicação não crie retrospectivas "vazias" por engano.</p>
     */
    protected Retrospectiva() {
    }

    // ---- Getters: usados pelos DTOs de resposta e pelos testes ----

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

    public UUID getCodigoAcesso() {
        return codigoAcesso;
    }

    public int getMaxVotosPorParticipante() {
        return maxVotosPorParticipante;
    }

    // Para boolean, a convenção JavaBeans usa o prefixo "is" em vez de "get".
    public boolean isCartoesOcultos() {
        return cartoesOcultos;
    }

    public boolean isVotacaoHabilitada() {
        return votacaoHabilitada;
    }

    public boolean isContagemVotosVisivel() {
        return contagemVotosVisivel;
    }

    /**
     * Regra de negócio: encerra a retrospectiva.
     *
     * <p>A regra fica na entidade (e não no service) porque é ela quem conhece o próprio estado.
     * Se já estiver encerrada, lança {@link RetrospectivaEncerradaException}, que o
     * {@code GlobalExceptionHandler} transforma em HTTP 409.</p>
     *
     * <p>Note que não existe nenhum {@code save()} depois desta chamada no {@code RetrospectivaService}:
     * como o objeto foi carregado dentro de uma transação, o Hibernate percebe a alteração
     * (<i>dirty checking</i>) e faz o UPDATE sozinho no commit.</p>
     */
    public void encerrar() {
        if (this.status == RetrospectivaStatus.ENCERRADA) {
            throw new RetrospectivaEncerradaException(id);
        }
        this.status = RetrospectivaStatus.ENCERRADA;
        this.dataEncerramento = Instant.now();

    }


}
