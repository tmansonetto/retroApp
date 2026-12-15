package com.tmansonetto.retroapp.exception;

import java.util.UUID;

/**
 * Exceção de negócio: "nenhuma retrospectiva foi encontrada".
 *
 * <p>Para que serve: sinalizar que a retrospectiva pedida não existe no banco.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>É lançada pelo {@code RetrospectivaService}, dentro de {@code orElseThrow(...)}, quando o
 *       {@code RetrospectivaRepository} devolve um {@code Optional} vazio;</li>
 *   <li>É capturada pelo {@link GlobalExceptionHandler}, que responde com HTTP 404 Not Found.</li>
 * </ul></p>
 *
 * <p>Tem dois construtores (sobrecarga) porque uma retrospectiva pode ser procurada de duas formas:
 * pelo {@code id} interno (rotas {@code /retrospectivas/...}) ou pelo {@code codigoAcesso}
 * dos participantes (rota {@code /acesso/...}).</p>
 */
public class RetrospectivaNaoEncontradaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** Usado nas buscas pelo id (ex.: GET /retrospectivas/{id} e PATCH /retrospectivas/{id}/encerrar). */
    public RetrospectivaNaoEncontradaException(Integer id) {
        super("Retrospectiva não encontrada com o id " + id);
    }

    /** Usado na busca pelo código de acesso (GET /acesso/{codigoAcesso}). */
    public RetrospectivaNaoEncontradaException(UUID codigoAcesso) {
        super("Retrospectiva não encontrada com o código " + codigoAcesso);
    }
}
