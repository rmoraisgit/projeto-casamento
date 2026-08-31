package br.com.casamento.application.port.in;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;

import java.util.UUID;

/**
 * Porta de entrada para atualização do evento existente.
 */
public interface AtualizarEventoUseCase {

    /**
     * Atualiza todos os dados do evento. É uma substituição completa, não parcial:
     * os quatro campos são obrigatórios a cada chamada.
     *
     * @param id    identificador do evento a atualizar
     * @param dados novos nome, data, endereço do local e limite máximo de convidados
     * @return o evento com os dados já atualizados e persistidos
     * @throws EventoNaoEncontradoException se não houver evento com esse identificador
     * @throws IllegalArgumentException     se os dados violarem as regras do domínio
     *                                      (campo obrigatório ausente, tamanho excedido ou limite menor que 1)
     */
    Evento executar(UUID id, DadosEvento dados);
}
