package br.com.casamento.domain.exception;

public class EventoNaoEncontradoException extends RuntimeException {

    public EventoNaoEncontradoException() {
        super("Evento não encontrado");
    }
}
