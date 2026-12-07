package com.tmansonetto.retroapp.retrospectiva;

import java.time.Instant;

public record RetrospectivaResumoResponse(
        Integer id,
        String titulo,
        RetrospectivaStatus status,
        Instant dataCriacao,
        Instant dataEncerramento

) {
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
