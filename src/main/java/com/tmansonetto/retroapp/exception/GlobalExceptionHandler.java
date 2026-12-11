package com.tmansonetto.retroapp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult()
                .getFieldErrors()
                .forEach((error) -> errors
                        .putIfAbsent(error.getField()
                                , error.getDefaultMessage()));

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,"Um ou mais campos inválidos");
        problema.setTitle("Dados inválidos");
        problema.setProperty("erros", errors);
        return problema;
    }

    @ExceptionHandler(RetrospectivaNaoEncontradaException.class)
    public ProblemDetail tratarRetrospectivaNaoEncontrada(RetrospectivaNaoEncontradaException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problema.setTitle("Retrospectiva não encontrada");
        return problema;
    }

    @ExceptionHandler(RetrospectivaEncerradaException.class)
    public ProblemDetail tratarRetrospectivaEncerrada(RetrospectivaEncerradaException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problema.setTitle("Retrospectiva já encerrada");
        return problema;
    }
}
