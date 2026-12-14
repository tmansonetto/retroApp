package com.tmansonetto.retroapp.retrospectiva;

import java.time.Instant;

public record RetrospectivaAcessoResponse(
        String titulo,
        String descricao,
        RetrospectivaStatus status,
        Instant dataCriacao,
        Instant dataEncerramento
) {
    public static RetrospectivaAcessoResponse of(Retrospectiva retrospectiva) {
        return new RetrospectivaAcessoResponse(
                retrospectiva.getTitulo(),
                retrospectiva.getDescricao(),
                retrospectiva.getStatus(),
                retrospectiva.getDataCriacao(),
                retrospectiva.getDataEncerramento()

        );
    }
}

