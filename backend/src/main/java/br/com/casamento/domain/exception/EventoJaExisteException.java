package br.com.casamento.domain.exception;

public class EventoJaExisteException extends RuntimeException {

    public EventoJaExisteException() {
        super("Já existe um evento cadastrado");
    }
}
