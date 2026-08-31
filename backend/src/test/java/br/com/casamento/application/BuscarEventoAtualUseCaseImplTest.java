package br.com.casamento.application;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.port.in.BuscarEventoAtualUseCase;
import br.com.casamento.application.port.in.CriarEventoUseCase;
import br.com.casamento.application.usecase.BuscarEventoAtualUseCaseImpl;
import br.com.casamento.application.usecase.CriarEventoUseCaseImpl;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BuscarEventoAtualUseCaseImplTest {

    private FakeEventoRepository repositorio;
    private BuscarEventoAtualUseCase buscarEventoAtual;
    private CriarEventoUseCase criarEvento;

    @BeforeEach
    void setUp() {
        repositorio = new FakeEventoRepository();
        buscarEventoAtual = new BuscarEventoAtualUseCaseImpl(repositorio);
        criarEvento = new CriarEventoUseCaseImpl(repositorio);
    }

    @Test
    void deveRetornarEventoQuandoExiste() {
        criarEvento.executar(new DadosEvento("Casamento", LocalDate.of(2027, 6, 12), "Salão ABC", 100));

        Evento evento = buscarEventoAtual.executar();

        assertThat(evento.getNome()).isEqualTo("Casamento");
    }

    @Test
    void deveLancarExcecaoQuandoNaoExisteEvento() {
        assertThatThrownBy(() -> buscarEventoAtual.executar())
                .isInstanceOf(EventoNaoEncontradoException.class);
    }
}
