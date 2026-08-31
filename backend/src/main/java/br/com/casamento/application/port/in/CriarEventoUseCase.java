package br.com.casamento.application.port.in;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.domain.exception.EventoJaExisteException;
import br.com.casamento.domain.model.Evento;

/**
 * Porta de entrada para criação do evento único do casamento.
 */
public interface CriarEventoUseCase {

    /**
     * Cria o evento do casamento. O sistema comporta no máximo um evento.
     *
     * @param dados nome, data, endereço do local e limite máximo de convidados
     * @return o evento criado, já com o identificador atribuído
     * @throws EventoJaExisteException  se já houver um evento cadastrado
     * @throws IllegalArgumentException se os dados violarem as regras do domínio
     *                                  (campo obrigatório ausente, tamanho excedido ou limite menor que 1)
     */
    Evento executar(DadosEvento dados);
}
