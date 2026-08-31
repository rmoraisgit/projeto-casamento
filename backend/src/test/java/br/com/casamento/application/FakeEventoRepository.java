package br.com.casamento.application;

import br.com.casamento.application.port.out.EventoRepositoryPort;
import br.com.casamento.domain.model.Evento;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Fake em memória da porta de repositório, usado nos testes de caso de uso
 * (sem nenhuma dependência de infraestrutura/framework).
 */
public class FakeEventoRepository implements EventoRepositoryPort {

    private final Map<UUID, Evento> armazenamento = new LinkedHashMap<>();

    @Override
    public Optional<Evento> buscarPorId(UUID id) {
        return Optional.ofNullable(armazenamento.get(id));
    }

    @Override
    public List<Evento> listarTodos() {
        // Mesma ordem semântica do EventoRepositoryAdapter: data crescente, id como
        // desempate. O id é comparado pela representação em texto (não por UUID::compareTo,
        // que é uma comparação com sinal) para casar com a ordenação de bytes sem sinal que
        // o Postgres usa para a coluna uuid.
        return armazenamento.values().stream()
                .sorted(Comparator.comparing(Evento::getData)
                        .thenComparing(evento -> evento.getId().toString()))
                .toList();
    }

    @Override
    public Evento salvar(Evento evento) {
        armazenamento.put(evento.getId(), evento);
        return evento;
    }
}
