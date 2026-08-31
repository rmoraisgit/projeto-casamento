package br.com.casamento.application.port.in;

import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;

/**
 * Porta de entrada para consulta do evento atual do casamento.
 */
public interface BuscarEventoAtualUseCase {

    /**
     * Devolve o evento do casamento. Como existe no máximo um, não recebe identificador.
     * A ausência de evento é tratada como situação excepcional, e não como retorno vazio.
     *
     * @return o evento cadastrado
     * @throws EventoNaoEncontradoException se nenhum evento tiver sido criado ainda
     */
    Evento executar();
}
