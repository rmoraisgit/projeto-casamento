package br.com.casamento.application.port.out;

import br.com.casamento.domain.model.Evento;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saída para persistência do Evento. Implementada por um adapter em infrastructure.
 */
public interface EventoRepositoryPort {

    boolean existeEvento();

    Optional<Evento> buscarAtual();

    Optional<Evento> buscarPorId(UUID id);

    Evento salvar(Evento evento);
}
