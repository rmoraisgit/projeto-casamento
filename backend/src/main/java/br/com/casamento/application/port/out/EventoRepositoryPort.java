package br.com.casamento.application.port.out;

import br.com.casamento.domain.model.Evento;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saída para persistência do Evento. Implementada por um adapter em infrastructure.
 */
public interface EventoRepositoryPort {

    Optional<Evento> buscarPorId(UUID id);

    /**
     * Lista todos os eventos cadastrados. A ordem faz parte do contrato desta porta:
     * data crescente, com o id como critério de desempate quando duas datas coincidem,
     * garantindo resultado determinístico e estável entre chamadas.
     *
     * @return a lista de eventos, vazia quando não há nenhum cadastrado
     */
    List<Evento> listarTodos();

    Evento salvar(Evento evento);
}
