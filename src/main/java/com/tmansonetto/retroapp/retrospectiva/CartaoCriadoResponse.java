package com.tmansonetto.retroapp.retrospectiva;

import java.time.Instant;
import java.util.UUID;

public record CartaoCriadoResponse(
        Integer id,
        Integer colunaId,
        String texto,
        Instant dataCriacao,
        UUID tokenParticipante
) {
    public static CartaoCriadoResponse of(Cartao cartao) {
        return new CartaoCriadoResponse(
                cartao.getId(),
                cartao.getColuna().getId(),
                cartao.getTexto(),
                cartao.getDataCriacao(),
                cartao.getParticipante().getIdentificadorSecreto());
    }
}
