package br.com.casamento.application;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.port.in.BuscarEventoPorIdUseCase;
import br.com.casamento.application.port.in.CriarEventoUseCase;
import br.com.casamento.application.usecase.BuscarEventoPorIdUseCaseImpl;
import br.com.casamento.application.usecase.CriarEventoUseCaseImpl;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BuscarEventoPorIdUseCaseImplTest {

    private FakeEventoRepository repositorio;
    private BuscarEventoPorIdUseCase buscarEventoPorId;
    private CriarEventoUseCase criarEvento;

    @BeforeEach
    void setUp() {
        repositorio = new FakeEventoRepository();
        buscarEventoPorId = new BuscarEventoPorIdUseCaseImpl(repositorio);
        criarEvento = new CriarEventoUseCaseImpl(repositorio);
    }

    @Test
    void deveRetornarEventoQuandoExiste() {
        Evento criado = criarEvento.executar(new DadosEvento("Casamento", LocalDate.of(2027, 6, 12), "Salão ABC", 100));

        Evento evento = buscarEventoPorId.executar(criado.getId());

        assertThat(evento.getNome()).isEqualTo("Casamento");
    }

    @Test
    void deveLancarExcecaoQuandoIdNaoExiste() {
        assertThatThrownBy(() -> buscarEventoPorId.executar(UUID.randomUUID()))
                .isInstanceOf(EventoNaoEncontradoException.class);
    }
}
