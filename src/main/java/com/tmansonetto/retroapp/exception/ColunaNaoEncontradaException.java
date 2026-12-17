package com.tmansonetto.retroapp.exception;

/**
 * Exceção de negócio: "nenhuma coluna foi encontrada".
 *
 * <p>Para que serve: sinalizar que a coluna informada no {@code colunaId} do cartão não pode ser usada.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>É lançada pelo {@code CartaoService} em dois casos: a coluna não existe, ou existe mas pertence
 *       a outra retrospectiva (os dois casos recebem a mesma resposta, de propósito);</li>
 *   <li>É capturada pelo {@link GlobalExceptionHandler}, que responde com HTTP 404 Not Found.</li>
 * </ul></p>
 */
public class ColunaNaoEncontradaException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public ColunaNaoEncontradaException(Integer id) {
        super("Coluna não encontrada com o id " + id);
    }
}
