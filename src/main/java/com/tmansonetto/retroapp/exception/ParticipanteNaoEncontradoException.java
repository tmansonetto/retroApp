package com.tmansonetto.retroapp.exception;

public class ParticipanteNaoEncontradoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ParticipanteNaoEncontradoException() {
        super("Participante não encontrado para esta retrospectiva");
    }
}
