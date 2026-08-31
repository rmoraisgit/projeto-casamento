package br.com.casamento.application.port.in;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.domain.model.Evento;

/**
 * Porta de entrada para criação de um evento.
 */
public interface CriarEventoUseCase {

    /**
     * Cria um novo evento. O sistema comporta múltiplos eventos coexistindo.
     *
     * @param dados nome, data, endereço do local e limite máximo de convidados
     * @return o evento criado, já com o identificador atribuído
     * @throws IllegalArgumentException se os dados violarem as regras do domínio
     *                                  (campo obrigatório ausente, tamanho excedido ou limite menor que 1)
     */
    Evento executar(DadosEvento dados);
}
