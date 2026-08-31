package br.com.casamento.application.usecase;

import br.com.casamento.application.port.in.BuscarEventoAtualUseCase;
import br.com.casamento.application.port.out.EventoRepositoryPort;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;

public class BuscarEventoAtualUseCaseImpl implements BuscarEventoAtualUseCase {

    private final EventoRepositoryPort repositorio;

    public BuscarEventoAtualUseCaseImpl(EventoRepositoryPort repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Evento executar() {
        return repositorio.buscarAtual().orElseThrow(EventoNaoEncontradoException::new);
    }
}
