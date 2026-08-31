package br.com.casamento.infrastructure.config;

import br.com.casamento.application.port.EventoRepositoryPort;
import br.com.casamento.application.usecase.AtualizarEvento;
import br.com.casamento.application.usecase.BuscarEventoAtual;
import br.com.casamento.application.usecase.CriarEvento;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declara os casos de uso (camada application, sem framework) como beans Spring.
 * A anotação fica aqui, em infrastructure, para manter application livre de Spring.
 */
@Configuration
public class UseCaseConfig {

    @Bean
    public CriarEvento criarEvento(EventoRepositoryPort repositorio) {
        return new CriarEvento(repositorio);
    }

    @Bean
    public BuscarEventoAtual buscarEventoAtual(EventoRepositoryPort repositorio) {
        return new BuscarEventoAtual(repositorio);
    }

    @Bean
    public AtualizarEvento atualizarEvento(EventoRepositoryPort repositorio) {
        return new AtualizarEvento(repositorio);
    }
}
