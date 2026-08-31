package br.com.casamento.application;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.usecase.AtualizarEvento;
import br.com.casamento.application.usecase.CriarEvento;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AtualizarEventoTest {

    private FakeEventoRepository repositorio;
    private AtualizarEvento atualizarEvento;
    private CriarEvento criarEvento;

    @BeforeEach
    void setUp() {
        repositorio = new FakeEventoRepository();
        atualizarEvento = new AtualizarEvento(repositorio);
        criarEvento = new CriarEvento(repositorio);
    }

    @Test
    void deveAtualizarEventoExistente() {
        Evento evento = criarEvento.executar(new DadosEvento("Casamento", LocalDate.of(2027, 6, 12), "Salão ABC", 100));

        DadosEvento novosDados = new DadosEvento("Novo nome", LocalDate.of(2027, 7, 1), "Novo endereço", 150);
        Evento atualizado = atualizarEvento.executar(evento.getId(), novosDados);

        assertThat(atualizado.getNome()).isEqualTo("Novo nome");
        assertThat(atualizado.getEnderecoLocal()).isEqualTo("Novo endereço");
        assertThat(atualizado.getLimiteMaximoConvidados()).isEqualTo(150);
    }

    @Test
    void deveLancarExcecaoQuandoIdNaoExiste() {
        DadosEvento dados = new DadosEvento("Casamento", LocalDate.of(2027, 6, 12), "Salão ABC", 100);

        assertThatThrownBy(() -> atualizarEvento.executar(UUID.randomUUID(), dados))
                .isInstanceOf(EventoNaoEncontradoException.class);
    }
}
