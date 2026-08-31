package br.com.casamento.application.usecase;

import br.com.casamento.application.port.EventoRepositoryPort;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;

public class BuscarEventoAtual {

    private final EventoRepositoryPort repositorio;

    public BuscarEventoAtual(EventoRepositoryPort repositorio) {
        this.repositorio = repositorio;
    }

    public Evento executar() {
        return repositorio.buscarAtual().orElseThrow(EventoNaoEncontradoException::new);
    }
}
