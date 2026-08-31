package br.com.casamento.application.port.in;

import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;

import java.util.UUID;

/**
 * Porta de entrada para consulta de um evento específico por identificador.
 */
public interface BuscarEventoPorIdUseCase {

    /**
     * Devolve o evento identificado por {@code id}.
     *
     * @param id identificador do evento
     * @return o evento correspondente
     * @throws EventoNaoEncontradoException se não houver evento com esse identificador
     */
    Evento executar(UUID id);
}
