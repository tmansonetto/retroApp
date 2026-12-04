package com.tmansonetto.retroapp.retrospectiva;

import java.time.Instant;

public record RetrospectivaResponse(
        Integer id,
        String titulo,
        String descricao,
        StatusRetrospectiva status,
        Instant dataCriacao,
        Instant dataEncerramento
) {
    public static RetrospectivaResponse de(Retrospectiva retrospectiva) {
        return new RetrospectivaResponse(
                retrospectiva.getId(),
                retrospectiva.getTitulo(),
                retrospectiva.getDescricao(),
                retrospectiva.getStatus(),
                retrospectiva.getDataCriacao(),
                retrospectiva.getDataEncerramento()
        );

    }
}
