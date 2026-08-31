package br.com.casamento.application.usecase;

import br.com.casamento.application.port.in.ListarEventosUseCase;
import br.com.casamento.application.port.out.EventoRepositoryPort;
import br.com.casamento.domain.model.Evento;

import java.util.List;

public class ListarEventosUseCaseImpl implements ListarEventosUseCase {

    private final EventoRepositoryPort repositorio;

    public ListarEventosUseCaseImpl(EventoRepositoryPort repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public List<Evento> executar() {
        return repositorio.listarTodos();
    }
}
