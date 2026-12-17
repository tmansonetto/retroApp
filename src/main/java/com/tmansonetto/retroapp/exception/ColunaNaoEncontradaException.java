package com.tmansonetto.retroapp.exception;

public class ColunaNaoEncontradaException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public ColunaNaoEncontradaException(Integer id) {
        super("Coluna não encontrada com o id " + id);
    }
}
