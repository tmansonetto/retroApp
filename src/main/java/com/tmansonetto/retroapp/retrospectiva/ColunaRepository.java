package com.tmansonetto.retroapp.retrospectiva;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório de acesso ao banco para a entidade {@link Coluna}.
 *
 * <p>Para que serve: assim como o {@link RetrospectivaRepository}, é só uma interface; o Spring Data JPA
 * gera a implementação em tempo de execução. Ao estender {@code JpaRepository<Coluna, Integer>}, ganha
 * métodos prontos como {@code save}, {@code saveAll} e {@code findById}.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>É injetado no {@link RetrospectivaService}, que usa {@code saveAll} para gravar as colunas do
 *       modelo escolhido logo após criar a retrospectiva;</li>
 *   <li>Lê e grava objetos {@link Coluna} na tabela {@code coluna};</li>
 *   <li>Também é usado diretamente nos testes para conferir as colunas criadas.</li>
 * </ul></p>
 */
public interface ColunaRepository extends JpaRepository<Coluna, Integer> {

    /**
     * <i>Query method</i>: busca as colunas de uma retrospectiva, ordenadas pela posição no quadro.
     *
     * <p>"RetrospectivaId" navega pela relação: {@code retrospectiva} (campo da {@link Coluna}) +
     * {@code id} (campo da {@link Retrospectiva}). Em SQL aproximado:
     * {@code SELECT * FROM coluna WHERE retrospectiva_id = ? ORDER BY ordem}.</p>
     *
     * <p>Se a retrospectiva não tiver colunas (ou não existir), devolve uma lista vazia, nunca {@code null}.</p>
     */
    List<Coluna> findByRetrospectivaIdOrderByOrdem(Integer retrospectivaId);
}
