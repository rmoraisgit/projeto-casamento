package br.com.casamento.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EventoSpringDataRepository extends JpaRepository<EventoJpaEntity, UUID> {
}
