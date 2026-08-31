package br.com.casamento.application.usecase;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.port.EventoRepositoryPort;
import br.com.casamento.domain.exception.EventoJaExisteException;
import br.com.casamento.domain.model.Evento;

public class CriarEvento {

    private final EventoRepositoryPort repositorio;

    public CriarEvento(EventoRepositoryPort repositorio) {
        this.repositorio = repositorio;
    }

    public Evento executar(DadosEvento dados) {
        if (repositorio.existeEvento()) {
            throw new EventoJaExisteException();
        }
        Evento evento = Evento.novo(dados.nome(), dados.data(), dados.enderecoLocal(), dados.limiteMaximoConvidados());
        return repositorio.salvar(evento);
    }
}
