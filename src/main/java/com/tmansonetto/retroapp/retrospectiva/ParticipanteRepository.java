package com.tmansonetto.retroapp.retrospectiva;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositório de acesso ao banco para a entidade {@link Participante}.
 *
 * <p>Para que serve: interface cuja implementação é gerada pelo Spring Data JPA. Além dos métodos
 * prontos do {@code JpaRepository} ({@code save}, {@code findById}...), declara as consultas abaixo
 * como <i>query methods</i>: o Spring monta o SQL a partir do nome do método.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>É injetado no {@link CartaoService}, que o usa para reconhecer o participante pelo token
 *       ou gravar um participante novo;</li>
 *   <li>Lê e grava objetos {@link Participante} na tabela {@code participante};</li>
 *   <li>Também é usado nos testes para conferir os participantes criados.</li>
 * </ul></p>
 */
public interface ParticipanteRepository extends JpaRepository<Participante, Integer> {

    /**
     * Busca um participante pelo token ({@code identificadorSecreto}), <b>dentro</b> de uma retrospectiva.
     *
     * <p>Em SQL aproximado: {@code SELECT * FROM participante WHERE retrospectiva_id = ? AND identificador_secreto = ?}.
     * Filtrar também pela retrospectiva impede que o token de uma retrospectiva seja aceito em outra:
     * nesse caso, o resultado é um {@code Optional} vazio.</p>
     */
    Optional<Participante> findByRetrospectivaIdAndIdentificadorSecreto(Integer retrospectivaId, UUID identificadorSecreto);

    /**
     * Conta quantos participantes a retrospectiva tem
     * ({@code SELECT COUNT(*) FROM participante WHERE retrospectiva_id = ?}).
     * Hoje é usado nos testes, para provar que uma requisição recusada não criou participante.
     */
    long countByRetrospectivaId(Integer retrospectivaId);
}
