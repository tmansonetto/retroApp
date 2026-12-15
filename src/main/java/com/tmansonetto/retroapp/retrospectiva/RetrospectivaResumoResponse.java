package com.tmansonetto.retroapp.retrospectiva;

import java.time.Instant;

/**
 * DTO de <b>saída</b> resumido, usado na listagem ({@code GET /retrospectivas}).
 *
 * <p>Para que serve: em uma lista, não é preciso trazer tudo de cada item. Este record deixa de fora a
 * {@code descricao} (texto que pode ser longo) e o {@code codigoAcesso} (que só deve aparecer ao abrir
 * uma retrospectiva específica). Isso deixa a resposta mais leve e expõe menos informação.</p>
 *
 * <p>Como interage com as outras classes: o {@link RetrospectivaService#listar()} usa
 * {@code .map(RetrospectivaResumoResponse::of)} para converter cada {@link Retrospectiva} vinda do
 * {@link RetrospectivaRepository}, e o {@link RetrospectivaController#listar()} devolve a lista em JSON.
 * Para ver os detalhes, o cliente usa o {@code id} em {@code GET /retrospectivas/{id}}.</p>
 */
public record RetrospectivaResumoResponse(
        Integer id,
        String titulo,
        RetrospectivaStatus status,
        Instant dataCriacao,
        Instant dataEncerramento

) {
    /** Método de fábrica: converte a entidade no DTO resumido. */
    public static RetrospectivaResumoResponse of(Retrospectiva retrospectiva) {
        return new RetrospectivaResumoResponse(
                retrospectiva.getId(),
                retrospectiva.getTitulo(),
                retrospectiva.getStatus(),
                retrospectiva.getDataCriacao(),
                retrospectiva.getDataEncerramento()
        );
    }
}
