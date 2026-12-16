package com.tmansonetto.retroapp.retrospectiva;

import jakarta.persistence.*;

/**
 * Entidade JPA que representa uma <b>coluna</b> do quadro de uma retrospectiva
 * (ex.: "O que foi bem", "O que pode melhorar", "Ações").
 *
 * <p>Para que serve: cada instância corresponde a uma linha da tabela {@code coluna} (criada na
 * migration V4). As colunas organizam os cartões que os participantes vão escrever, e a
 * {@code ordem} define a posição de cada uma no quadro, da esquerda para a direita.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>Pertence a uma {@link Retrospectiva} (relação muitos-para-um: uma retrospectiva tem várias colunas).
 *       A relação é <i>unidirecional</i>: a coluna conhece a retrospectiva, mas a retrospectiva não tem
 *       uma lista de colunas;</li>
 *   <li>É criada pelo {@link RetrospectivaService#criar}, a partir dos títulos do {@link ModeloColunas}
 *       escolhido na criação da retrospectiva;</li>
 *   <li>{@link ColunaRepository} grava e busca objetos desta classe no banco.</li>
 * </ul></p>
 *
 * <p>Assim como a {@link Retrospectiva}, não tem setters: depois de criada, a coluna não muda.</p>
 */
@Entity // sem @Table: o nome da tabela é o nome da classe ("coluna").
public class Coluna {

    // Chave primária gerada pelo banco ("GENERATED ALWAYS AS IDENTITY" na migration V4).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Retrospectiva dona da coluna, gravada na chave estrangeira "retrospectiva_id".
    // LAZY: ao carregar uma coluna, o Hibernate só busca a retrospectiva no banco se ela for usada.
    // optional = false: toda coluna precisa de uma retrospectiva (espelha o NOT NULL da migration).
    // No banco, ON DELETE CASCADE apaga as colunas junto com a retrospectiva.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "retrospectiva_id", nullable = false)
    private Retrospectiva retrospectiva;

    // Texto exibido no topo da coluna (mesmo limite de 100 caracteres da migration V4).
    @Column(nullable = false, length = 100)
    private String titulo;

    // Posição da coluna no quadro, começando em 1. No banco há CHECK (ordem >= 1) e a constraint
    // uk_coluna_retrospectiva_ordem impede duas colunas com a mesma ordem na mesma retrospectiva.
    @Column(nullable = false)
    private int ordem;

    /**
     * Construtor vazio exigido pelo JPA. É {@code protected} para que o código da aplicação
     * não crie colunas "vazias" por engano.
     */
    protected Coluna() {
    }

    /**
     * Construtor usado pela aplicação para criar uma coluna nova.
     *
     * @param retrospectiva retrospectiva à qual a coluna pertence (já salva no banco, com id)
     * @param titulo        texto exibido no topo da coluna
     * @param ordem         posição da coluna no quadro, a partir de 1
     */
    public Coluna(Retrospectiva retrospectiva, String titulo, int ordem) {
        this.retrospectiva = retrospectiva;
        this.titulo = titulo;
        this.ordem = ordem;
    }

    // ---- Getters: usados pelos testes (e, no futuro, pelos DTOs de resposta) ----

    public Integer getId() {
        return id;
    }

    public Retrospectiva getRetrospectiva() {
        return retrospectiva;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getOrdem() {
        return ordem;
    }
}
