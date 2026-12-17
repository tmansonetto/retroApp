package com.tmansonetto.retroapp.exception;

/**
 * Exceção de negócio: "esta retrospectiva já foi encerrada".
 *
 * <p>Para que serve: representa duas regras ligadas ao encerramento: uma retrospectiva só pode ser
 * encerrada uma vez, e depois de encerrada não aceita mais alterações (como novos cartões).</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>É lançada pelo método {@code Retrospectiva.encerrar()} (a regra fica na própria entidade);</li>
 *   <li>Também é lançada pelo {@code CartaoService} ao tentar criar um cartão em retrospectiva encerrada;</li>
 *   <li>Sobe pelo {@code RetrospectivaService} e pelo {@code RetrospectivaController} sem ser tratada;</li>
 *   <li>É capturada pelo {@link GlobalExceptionHandler}, que a converte em HTTP 409 Conflict.</li>
 * </ul></p>
 *
 * <p>Por ser uma {@link RuntimeException} (exceção não checada), não obriga quem chama a declarar
 * {@code throws} nem a usar {@code try/catch}. Ela também faz o {@code @Transactional} do service
 * desfazer (rollback) a transação automaticamente.</p>
 */
public class RetrospectivaEncerradaException extends RuntimeException {
    // Exceções são Serializable; declarar o serialVersionUID evita aviso do compilador
    // e fixa a "versão" da classe para serialização.
    private static final long serialVersionUID = 1L;

    /** Usado ao tentar encerrar de novo uma retrospectiva (PATCH /retrospectivas/{id}/encerrar). */
    public RetrospectivaEncerradaException(Integer id) {
        // A mensagem passada ao super() é a que o GlobalExceptionHandler usa como "detail".
        super("Retrospectiva já encerrada com o id " + id);
    }

    /**
     * Usado nas rotas dos participantes ({@code /acesso/...}), ao tentar alterar uma retrospectiva encerrada.
     * Não cita o id porque o participante só conhece o código de acesso; o id interno não é exposto a ele.
     */
    public RetrospectivaEncerradaException() {
        super ("A retrospectiva está encerrada e não aceita alterações");
    }


}
