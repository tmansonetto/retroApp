package com.tmansonetto.retroapp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tratador global de erros da API.
 *
 * <p>Para que serve: transforma exceções lançadas em qualquer parte da aplicação em respostas HTTP
 * padronizadas, com o status correto (400, 404, 409...) e um corpo JSON no formato
 * <b>Problem Details (RFC 9457)</b>: campos {@code type}, {@code title}, {@code status}, {@code detail}
 * e {@code instance}.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>{@link RestControllerAdvice} faz o Spring "aplicar" esta classe a todos os controllers
 *       ({@code RetrospectivaController}, {@code AcessoController} e {@code CartaoController}). Quando um
 *       deles, ou algo que ele chama (como o {@code RetrospectivaService}, o {@code CartaoService} ou a
 *       entidade {@code Retrospectiva}), lança uma exceção,
 *       o Spring procura aqui um método {@link ExceptionHandler} para aquele tipo de exceção.
 *       Isso vale tanto para as exceções de negócio da aplicação quanto para as do próprio Spring
 *       (validação e leitura do JSON);</li>
 *   <li>Assim, o controller e o service não precisam saber nada de HTTP: só lançam a exceção de negócio,
 *       e quem decide o código de status é esta classe.</li>
 * </ul></p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Erros de validação do corpo da requisição (400 Bad Request).
     *
     * <p>Lançada pelo Spring quando um parâmetro anotado com {@code @Valid} (por exemplo, o
     * {@code CriarRetrospectivaRequest} no {@code RetrospectivaController.criar}) viola alguma regra
     * do Bean Validation ({@code @NotBlank}, {@code @Size}...).</p>
     *
     * <p>Exemplo de resposta: {@code {"title": "Dados inválidos", "erros": {"titulo": "O título ... é obrigatório"}}}</p>
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException ex) {
        // LinkedHashMap mantém a ordem em que os erros foram encontrados.
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult()
                .getFieldErrors()
                // putIfAbsent: se um mesmo campo tiver mais de um erro, guarda apenas o primeiro.
                .forEach((error) -> errors
                        .putIfAbsent(error.getField()
                                , error.getDefaultMessage()));

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Um ou mais campos inválidos");
        problema.setTitle("Dados inválidos");
        // setProperty adiciona um campo extra ("erros") ao JSON padrão do ProblemDetail.
        problema.setProperty("erros", errors);
        return problema;
    }

    /**
     * Retrospectiva inexistente (404 Not Found).
     *
     * <p>Lançada pelo {@code RetrospectivaService} quando a busca por id ou por código de acesso
     * não encontra nenhum registro no banco.</p>
     */
    @ExceptionHandler(RetrospectivaNaoEncontradaException.class)
    public ProblemDetail tratarRetrospectivaNaoEncontrada(RetrospectivaNaoEncontradaException ex) {
        // A mensagem da exceção ("Retrospectiva não encontrada com o id X") vira o campo "detail".
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problema.setTitle("Retrospectiva não encontrada");
        return problema;
    }

    /**
     * Operação em uma retrospectiva que já está encerrada (409 Conflict).
     *
     * <p>Lançada pela própria entidade, no método {@code Retrospectiva.encerrar()}, ao encerrar duas vezes,
     * e pelo {@code CartaoService}, ao tentar criar um cartão depois do encerramento. O 409 indica que a
     * requisição é válida, mas conflita com o estado atual do recurso.</p>
     */
    @ExceptionHandler(RetrospectivaEncerradaException.class)
    public ProblemDetail tratarRetrospectivaEncerrada(RetrospectivaEncerradaException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problema.setTitle("Retrospectiva já encerrada");
        return problema;
    }

    /**
     * Corpo da requisição que não pôde ser lido (400 Bad Request).
     *
     * <p>Lançada pelo Spring/Jackson <b>antes</b> da validação, quando o JSON não pode ser convertido no
     * objeto esperado: JSON malformado (ex.: falta fechar uma chave) ou um valor de tipo incompatível,
     * como um {@code "modelo"} que não existe no enum {@code ModeloColunas}.</p>
     *
     * <p>A mensagem original da exceção não é repassada ao cliente porque expõe detalhes internos
     * (nomes de classes, posição do erro no parser). Por isso o {@code detail} é um texto fixo.</p>
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail tratarCorpoIlegivel(HttpMessageNotReadableException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "O corpo da requisição é inválido ou contém um valor não aceito");
        problema.setTitle("Requisição inválida");
        return problema;
    }

    /**
     * Coluna inexistente ou de outra retrospectiva (404 Not Found).
     *
     * <p>Lançada pelo {@code CartaoService} quando o {@code colunaId} do cartão não aponta para uma
     * coluna da retrospectiva do link de acesso.</p>
     */
    @ExceptionHandler(ColunaNaoEncontradaException.class)
    public ProblemDetail tratarColunaNaoEncontrada(ColunaNaoEncontradaException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,ex.getMessage());
        problemDetail.setTitle("Coluna não encontrada");
        return problemDetail;
    }

    /**
     * Token de participante inválido para a retrospectiva (404 Not Found).
     *
     * <p>Lançada pelo {@code CartaoService} quando o cabeçalho {@code X-Participante-Token} não corresponde
     * a nenhum participante da retrospectiva do link de acesso.</p>
     */
    @ExceptionHandler(ParticipanteNaoEncontradoException.class)
    public ProblemDetail tratarParticipanteNaoEncontrado(ParticipanteNaoEncontradoException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Participante não encontrado");
        return problemDetail;
    }


}
