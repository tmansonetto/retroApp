package com.tmansonetto.retroapp.exception;

public class RetrospectivaEncerradaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RetrospectivaEncerradaException(Integer id) {
        super("Retrospectiva já encerrada com o id " + id);
    }
}
