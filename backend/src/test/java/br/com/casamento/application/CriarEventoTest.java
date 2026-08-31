package br.com.casamento.application;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.usecase.CriarEvento;
import br.com.casamento.domain.exception.EventoJaExisteException;
import br.com.casamento.domain.model.Evento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CriarEventoTest {

    private FakeEventoRepository repositorio;
    private CriarEvento criarEvento;

    @BeforeEach
    void setUp() {
        repositorio = new FakeEventoRepository();
        criarEvento = new CriarEvento(repositorio);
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
