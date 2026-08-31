package br.com.casamento.application.usecase;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.port.in.AtualizarEventoUseCase;
import br.com.casamento.application.port.out.EventoRepositoryPort;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;

import java.util.UUID;

public class AtualizarEventoUseCaseImpl implements AtualizarEventoUseCase {

    private final EventoRepositoryPort repositorio;

    public AtualizarEventoUseCaseImpl(EventoRepositoryPort repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Evento executar(UUID id, DadosEvento dados) {
        Evento evento = repositorio.buscarPorId(id).orElseThrow(EventoNaoEncontradoException::new);
        evento.atualizar(dados.nome(), dados.data(), dados.enderecoLocal(), dados.limiteMaximoConvidados());
        return repositorio.salvar(evento);
    }
}
