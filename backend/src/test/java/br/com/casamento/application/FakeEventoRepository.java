package br.com.casamento.application;

import br.com.casamento.application.port.out.EventoRepositoryPort;
import br.com.casamento.domain.model.Evento;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Fake em memória da porta de repositório, usado nos testes de caso de uso
 * (sem nenhuma dependência de infraestrutura/framework).
 */
public class FakeEventoRepository implements EventoRepositoryPort {

    private final Map<UUID, Evento> armazenamento = new HashMap<>();

    @Override
    public boolean existeEvento() {
        return !armazenamento.isEmpty();
    }

    @Override
    public Optional<Evento> buscarAtual() {
        return armazenamento.values().stream().findFirst();
    }

    @Override
    public Optional<Evento> buscarPorId(UUID id) {
        return Optional.ofNullable(armazenamento.get(id));
    }

    @Override
    public Evento salvar(Evento evento) {
        armazenamento.put(evento.getId(), evento);
        return evento;
    }
}
