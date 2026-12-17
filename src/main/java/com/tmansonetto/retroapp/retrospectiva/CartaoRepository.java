package com.tmansonetto.retroapp.retrospectiva;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório de acesso ao banco para a entidade {@link Cartao}.
 *
 * <p>Para que serve: como os demais repositórios, é só uma interface; o Spring Data JPA gera a
 * implementação em tempo de execução. Ao estender {@code JpaRepository<Cartao, Integer>}, ganha
 * métodos prontos como {@code save} e {@code findById}. Por enquanto não precisa de consultas próprias.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>É injetado no {@link CartaoService}, que usa {@code save} para gravar o cartão novo;</li>
 *   <li>Lê e grava objetos {@link Cartao} na tabela {@code cartao};</li>
 *   <li>Também é usado diretamente no {@code CartaoRepositoryTests}.</li>
 * </ul></p>
 */
public interface CartaoRepository extends JpaRepository<Cartao, Integer> {
}
