package br.com.casamento.application;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.port.in.CriarEventoUseCase;
import br.com.casamento.application.port.in.ListarEventosUseCase;
import br.com.casamento.application.usecase.CriarEventoUseCaseImpl;
import br.com.casamento.application.usecase.ListarEventosUseCaseImpl;
import br.com.casamento.domain.model.Evento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ListarEventosUseCaseImplTest {

    private FakeEventoRepository repositorio;
    private ListarEventosUseCase listarEventos;
    private CriarEventoUseCase criarEvento;

    @BeforeEach
    void setUp() {
        repositorio = new FakeEventoRepository();
        listarEventos = new ListarEventosUseCaseImpl(repositorio);
        criarEvento = new CriarEventoUseCaseImpl(repositorio);
    }

    @Test
    void deveListarVazioQuandoNaoHaEventos() {
        assertThat(listarEventos.executar()).isEmpty();
    }

    @Test
    void deveListarTodosOsEventosCadastrados() {
        Evento primeiro = criarEvento.executar(new DadosEvento("Casamento A", LocalDate.of(2027, 6, 12), "Salão ABC", 100));
        Evento segundo = criarEvento.executar(new DadosEvento("Casamento B", LocalDate.of(2027, 8, 1), "Salão XYZ", 50));

        List<Evento> eventos = listarEventos.executar();

        assertThat(eventos).containsExactlyInAnyOrder(primeiro, segundo);
    }

    @Test
    void ordemDeveSerEstavelEntreChamadas() {
        criarEvento.executar(new DadosEvento("Casamento A", LocalDate.of(2027, 6, 12), "Salão ABC", 100));
        criarEvento.executar(new DadosEvento("Casamento B", LocalDate.of(2027, 8, 1), "Salão XYZ", 50));

        List<Evento> primeiraChamada = listarEventos.executar();
        List<Evento> segundaChamada = listarEventos.executar();

        assertThat(primeiraChamada).isEqualTo(segundaChamada);
    }
}
