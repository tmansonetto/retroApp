package com.tmansonetto.retroapp.retrospectiva;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de <b>saída</b> com os dados completos de uma retrospectiva (visão de gestão).
 *
 * <p>Para que serve: é o JSON devolvido por {@code POST /retrospectivas}, {@code GET /retrospectivas/{id}}
 * e {@code PATCH /retrospectivas/{id}/encerrar}. Diferente do {@link RetrospectivaAcessoResponse}, inclui
 * o {@code id} e o {@code codigoAcesso}, porque quem gerencia a retrospectiva precisa deles (o código é
 * usado para montar o link que será enviado aos participantes).</p>
 *
 * <p>Por que não devolver a entidade {@link Retrospectiva} direto? Porque o DTO:
 * <ul>
 *   <li>define o "contrato" da API, independente da estrutura do banco;</li>
 *   <li>evita expor campos internos por acidente quando a entidade ganhar novos atributos;</li>
 *   <li>evita problemas de serialização com objetos gerenciados pelo Hibernate.</li>
 * </ul></p>
 *
 * <p>Como interage com as outras classes: o {@link RetrospectivaService} chama {@link #of} para converter a
 * entidade, e o {@link RetrospectivaController} devolve o resultado ao cliente.</p>
 */
public record RetrospectivaResponse(
        Integer id,
        String titulo,
        String descricao,
        RetrospectivaStatus status,
        Instant dataCriacao,
        Instant dataEncerramento,
        UUID codigoAcesso,
        int maxVotosPorParticipante,
        boolean cartoesOcultos,
        boolean votacaoHabilitada,
        boolean contagemVotosVisivel
) {
    /** Método de fábrica: converte a entidade neste DTO, copiando campo a campo. */
    public static RetrospectivaResponse of(Retrospectiva retrospectiva) {
        return new RetrospectivaResponse(
                retrospectiva.getId(),
                retrospectiva.getTitulo(),
                retrospectiva.getDescricao(),
                retrospectiva.getStatus(),
                retrospectiva.getDataCriacao(),
                retrospectiva.getDataEncerramento(),
                retrospectiva.getCodigoAcesso(),
                retrospectiva.getMaxVotosPorParticipante(),
                retrospectiva.isCartoesOcultos(),
                retrospectiva.isVotacaoHabilitada(),
                retrospectiva.isContagemVotosVisivel()
        );

    }
}
