package br.com.casamento.application.usecase;

import br.com.casamento.application.port.in.BuscarEventoPorIdUseCase;
import br.com.casamento.application.port.out.EventoRepositoryPort;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;

import java.util.UUID;

public class BuscarEventoPorIdUseCaseImpl implements BuscarEventoPorIdUseCase {

    private final EventoRepositoryPort repositorio;

    public BuscarEventoPorIdUseCaseImpl(EventoRepositoryPort repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Evento executar(UUID id) {
        return repositorio.buscarPorId(id).orElseThrow(EventoNaoEncontradoException::new);
    }
}
