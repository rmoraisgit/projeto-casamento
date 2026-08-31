package br.com.casamento.application.port.in;

import br.com.casamento.domain.model.Evento;

import java.util.List;

/**
 * Porta de entrada para listagem de todos os eventos cadastrados.
 */
public interface ListarEventosUseCase {

    /**
     * Lista todos os eventos cadastrados, ordenados por data crescente; quando duas datas
     * coincidem, o id é o critério de desempate. Ordenação determinística e estável entre
     * chamadas.
     *
     * @return a lista de eventos, vazia quando não há nenhum cadastrado
     */
    List<Evento> executar();
}
