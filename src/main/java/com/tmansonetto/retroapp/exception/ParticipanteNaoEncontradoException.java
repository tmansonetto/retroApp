package com.tmansonetto.retroapp.exception;

/**
 * Exceção de negócio: "o token enviado não corresponde a nenhum participante desta retrospectiva".
 *
 * <p>Para que serve: sinalizar que o cabeçalho {@code X-Participante-Token} não é válido para a
 * retrospectiva do link (token inventado ou de outra retrospectiva).</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>É lançada pelo {@code CartaoService} quando o {@code ParticipanteRepository} devolve um
 *       {@code Optional} vazio;</li>
 *   <li>É capturada pelo {@link GlobalExceptionHandler}, que responde com HTTP 404 Not Found.</li>
 * </ul></p>
 *
 * <p>A mensagem não repete o token recebido: como ele funciona como uma senha, não deve aparecer na resposta.</p>
 */
public class ParticipanteNaoEncontradoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ParticipanteNaoEncontradoException() {
        super("Participante não encontrado para esta retrospectiva");
    }
}
