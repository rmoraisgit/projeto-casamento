package br.com.casamento.infrastructure.persistence;

import br.com.casamento.application.port.out.EventoRepositoryPort;
import br.com.casamento.domain.model.Evento;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class EventoRepositoryAdapter implements EventoRepositoryPort {

    private final EventoSpringDataRepository springDataRepository;

    public EventoRepositoryAdapter(EventoSpringDataRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public boolean existeEvento() {
        return springDataRepository.count() > 0;
    }

    @Override
    public Optional<Evento> buscarAtual() {
        return springDataRepository.findAll(PageRequest.of(0, 1, Sort.by(Sort.Direction.ASC, "id")))
                .stream()
                .findFirst()
                .map(this::paraDominio);
    }

    @Override
    public Optional<Evento> buscarPorId(UUID id) {
        return springDataRepository.findById(id).map(this::paraDominio);
    }

    @Override
    public Evento salvar(Evento evento) {
        EventoJpaEntity entidade = new EventoJpaEntity(
                evento.getId(),
                evento.getNome(),
                evento.getData(),
                evento.getEnderecoLocal(),
                evento.getLimiteMaximoConvidados()
        );
        EventoJpaEntity salva = springDataRepository.save(entidade);
        return paraDominio(salva);
    }

    private Evento paraDominio(EventoJpaEntity entidade) {
        return new Evento(
                entidade.getId(),
                entidade.getNome(),
                entidade.getData(),
                entidade.getEnderecoLocal(),
                entidade.getLimiteMaximoConvidados()
        );
    }
}
