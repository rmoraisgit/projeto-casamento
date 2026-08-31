package br.com.casamento.infrastructure.config;

import br.com.casamento.application.port.in.AtualizarEventoUseCase;
import br.com.casamento.application.port.in.BuscarEventoPorIdUseCase;
import br.com.casamento.application.port.in.CriarEventoUseCase;
import br.com.casamento.application.port.in.ListarEventosUseCase;
import br.com.casamento.application.port.out.EventoRepositoryPort;
import br.com.casamento.application.usecase.AtualizarEventoUseCaseImpl;
import br.com.casamento.application.usecase.BuscarEventoPorIdUseCaseImpl;
import br.com.casamento.application.usecase.CriarEventoUseCaseImpl;
import br.com.casamento.application.usecase.ListarEventosUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declara os casos de uso (camada application, sem framework) como beans Spring.
 * A anotação fica aqui, em infrastructure, para manter application livre de Spring.
 */
@Configuration
public class UseCaseConfig {

    @Bean
    public CriarEventoUseCase criarEvento(EventoRepositoryPort repositorio) {
        return new CriarEventoUseCaseImpl(repositorio);
    }

    @Bean
    public ListarEventosUseCase listarEventos(EventoRepositoryPort repositorio) {
        return new ListarEventosUseCaseImpl(repositorio);
    }

    @Bean
    public BuscarEventoPorIdUseCase buscarEventoPorId(EventoRepositoryPort repositorio) {
        return new BuscarEventoPorIdUseCaseImpl(repositorio);
    }

    @Bean
    public AtualizarEventoUseCase atualizarEvento(EventoRepositoryPort repositorio) {
        return new AtualizarEventoUseCaseImpl(repositorio);
    }
}
