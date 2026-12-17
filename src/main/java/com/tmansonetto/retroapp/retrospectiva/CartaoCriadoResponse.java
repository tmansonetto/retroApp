package com.tmansonetto.retroapp.retrospectiva;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de <b>saída</b> do {@code POST /acesso/{codigoAcesso}/cartoes}: o cartão recém-criado.
 *
 * <p>Para que serve: devolver ao participante os dados do cartão e, principalmente, o
 * {@code tokenParticipante}. Na primeira ação o participante ainda não tem token; é por esta resposta
 * que ele o recebe, para reenviá-lo no cabeçalho {@code X-Participante-Token} nas próximas requisições.</p>
 *
 * <p>De propósito, <b>não</b> inclui o {@code id} do participante nem dados da retrospectiva: a coluna
 * é identificada só pelo {@code colunaId}, que o cliente já conhece.</p>
 *
 * <p>Como interage com as outras classes: o {@link CartaoService#criar} converte a entidade {@link Cartao}
 * neste record pelo método {@link #of}, e o {@link CartaoController} o devolve com status 201.</p>
 */
public record CartaoCriadoResponse(
        Integer id,
        Integer colunaId,
        String texto,
        Instant dataCriacao,
        // É o identificadorSecreto do Participante, exposto com um nome mais claro para o cliente.
        UUID tokenParticipante
) {
    /**
     * Método de fábrica: cria o DTO a partir da entidade.
     *
     * <p>Ler {@code getColuna().getId()} e {@code getParticipante()} não gera consulta extra: as entidades
     * já estão carregadas na transação do service, que acabou de usá-las para criar o cartão.</p>
     */
    public static CartaoCriadoResponse of(Cartao cartao) {
        return new CartaoCriadoResponse(
                cartao.getId(),
                cartao.getColuna().getId(),
                cartao.getTexto(),
                cartao.getDataCriacao(),
                cartao.getParticipante().getIdentificadorSecreto());
    }
}
