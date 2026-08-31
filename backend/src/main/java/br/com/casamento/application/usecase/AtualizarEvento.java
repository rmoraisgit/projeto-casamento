package br.com.casamento.application.usecase;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.port.EventoRepositoryPort;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;

import java.util.UUID;

public class AtualizarEvento {

    private final EventoRepositoryPort repositorio;

    public AtualizarEvento(EventoRepositoryPort repositorio) {
        this.repositorio = repositorio;
    }

    public Evento executar(UUID id, DadosEvento dados) {
        Evento evento = repositorio.buscarPorId(id).orElseThrow(EventoNaoEncontradoException::new);
        evento.atualizar(dados.nome(), dados.data(), dados.enderecoLocal(), dados.limiteMaximoConvidados());
        return repositorio.salvar(evento);
    }
}
