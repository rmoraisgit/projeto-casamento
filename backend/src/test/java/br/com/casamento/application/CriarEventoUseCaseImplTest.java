package br.com.casamento.application;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.port.in.CriarEventoUseCase;
import br.com.casamento.application.usecase.CriarEventoUseCaseImpl;
import br.com.casamento.domain.exception.EventoJaExisteException;
import br.com.casamento.domain.model.Evento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CriarEventoUseCaseImplTest {

    private FakeEventoRepository repositorio;
    private CriarEventoUseCase criarEvento;

    @BeforeEach
    void setUp() {
        repositorio = new FakeEventoRepository();
        criarEvento = new CriarEventoUseCaseImpl(repositorio);
    }

    @Test
    void deveCriarEventoQuandoNaoExisteNenhum() {
        DadosEvento dados = new DadosEvento("Casamento", LocalDate.of(2027, 6, 12), "Salão ABC", 100);

        Evento evento = criarEvento.executar(dados);

        assertThat(evento.getId()).isNotNull();
        assertThat(repositorio.existeEvento()).isTrue();
    }

    @Test
    void deveRejeitarCriacaoQuandoJaExisteEvento() {
        DadosEvento dados = new DadosEvento("Casamento", LocalDate.of(2027, 6, 12), "Salão ABC", 100);
        criarEvento.executar(dados);

        assertThatThrownBy(() -> criarEvento.executar(dados))
                .isInstanceOf(EventoJaExisteException.class);
    }
}
