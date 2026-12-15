package com.tmansonetto.retroapp.retrospectiva;

import java.time.Instant;

/**
 * DTO de <b>saída</b> para os participantes (resposta do {@code GET /acesso/{codigoAcesso}}).
 *
 * <p>Para que serve: mostrar ao participante só o que ele precisa ver. De propósito, <b>não</b> inclui:
 * <ul>
 *   <li>{@code id}: identificador interno, usado apenas nas rotas de gestão;</li>
 *   <li>{@code codigoAcesso}: o participante já o tem (está na URL), e não há motivo para repeti-lo.</li>
 * </ul>
 * Os testes do {@code RetrospectivaControllerTests} conferem que esses campos não aparecem no JSON.</p>
 *
 * <p>Como interage com as outras classes: o {@link RetrospectivaService#buscarPorCodigoAcesso} converte a
 * entidade {@link Retrospectiva} neste record pelo método {@link #of}, e o {@link AcessoController} o
 * devolve. O Jackson transforma cada componente do record em um campo do JSON.</p>
 */
public record RetrospectivaAcessoResponse(
        String titulo,
        String descricao,
        RetrospectivaStatus status,
        Instant dataCriacao,
        Instant dataEncerramento
) {
    /**
     * Método de fábrica: cria o DTO a partir da entidade.
     *
     * <p>Concentrar a conversão aqui evita repetir o mapeamento campo a campo no service e
     * permite usá-lo como <i>method reference</i> ({@code RetrospectivaAcessoResponse::of}).</p>
     */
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

