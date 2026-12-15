package com.tmansonetto.retroapp.retrospectiva;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositório de acesso ao banco para a entidade {@link Retrospectiva}.
 *
 * <p>Para que serve: é a camada que conversa com o banco de dados. Repare que é só uma
 * <b>interface</b>, sem implementação: o Spring Data JPA cria a classe concreta em tempo de execução.</p>
 *
 * <p>Ao estender {@code JpaRepository<Retrospectiva, Integer>} (entidade e tipo do id), ganhamos de graça
 * métodos como {@code save}, {@code findById}, {@code findAll}, {@code deleteAll}, {@code count}...</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>É injetado no {@link RetrospectivaService}, o único lugar da aplicação que o usa;</li>
 *   <li>Lê e grava objetos {@link Retrospectiva} na tabela {@code retrospectiva};</li>
 *   <li>Também é usado diretamente nos testes para preparar dados.</li>
 * </ul></p>
 */
public interface RetrospectivaRepository extends JpaRepository<Retrospectiva, Integer> {

    /**
     * <i>Query method</i>: o Spring Data lê o nome do método e gera a consulta sozinho.
     * "findAll" + "OrderBy" + "DataCriacao" + "Desc" vira, em SQL aproximado:
     * {@code SELECT * FROM retrospectiva ORDER BY data_criacao DESC}.
     * Usado pelo {@link RetrospectivaService#listar()}.
     */
    List<Retrospectiva> findAllByOrderByDataCriacaoDesc();

    /**
     * Busca pelo código de acesso: {@code SELECT * FROM retrospectiva WHERE codigo_acesso = ?}.
     *
     * <p>Retorna {@link Optional} porque a retrospectiva pode não existir. Quem chama
     * ({@link RetrospectivaService#buscarPorCodigoAcesso}) decide o que fazer quando vier vazio.
     * No caso, lança {@code RetrospectivaNaoEncontradaException}.</p>
     */
    Optional<Retrospectiva> findByCodigoAcesso(UUID codigoAcesso);


}
