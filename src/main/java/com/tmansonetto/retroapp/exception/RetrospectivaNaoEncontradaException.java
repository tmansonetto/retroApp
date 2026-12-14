package com.tmansonetto.retroapp.exception;

import java.util.UUID;

public class RetrospectivaNaoEncontradaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RetrospectivaNaoEncontradaException(Integer id) {
        super("Retrospectiva não encontrada com o id " + id);
    }

    public RetrospectivaNaoEncontradaException(UUID codigoAcesso) {
        super("Retrospectiva não encontrada com o código " + codigoAcesso);
    }
}
