package br.com.casamento.application;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.port.in.AtualizarEventoUseCase;
import br.com.casamento.application.port.in.CriarEventoUseCase;
import br.com.casamento.application.usecase.AtualizarEventoUseCaseImpl;
import br.com.casamento.application.usecase.CriarEventoUseCaseImpl;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AtualizarEventoUseCaseImplTest {

    private FakeEventoRepository repositorio;
    private AtualizarEventoUseCase atualizarEvento;
    private CriarEventoUseCase criarEvento;

    @BeforeEach
    void setUp() {
        repositorio = new FakeEventoRepository();
        atualizarEvento = new AtualizarEventoUseCaseImpl(repositorio);
        criarEvento = new CriarEventoUseCaseImpl(repositorio);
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

    @Test
    void deveAtualizarApenasOEventoAlvoQuandoDoisEventosCoexistem() {
        Evento eventoA = criarEvento.executar(new DadosEvento("Casamento A", LocalDate.of(2027, 6, 12), "Salão ABC", 100));
        Evento eventoB = criarEvento.executar(new DadosEvento("Casamento B", LocalDate.of(2027, 8, 1), "Salão XYZ", 50));

        DadosEvento novosDados = new DadosEvento("Novo nome", LocalDate.of(2027, 7, 1), "Novo endereço", 150);
        atualizarEvento.executar(eventoA.getId(), novosDados);

        Evento eventoAAtualizado = repositorio.buscarPorId(eventoA.getId()).orElseThrow();
        assertThat(eventoAAtualizado.getNome()).isEqualTo("Novo nome");
        assertThat(eventoAAtualizado.getData()).isEqualTo(LocalDate.of(2027, 7, 1));
        assertThat(eventoAAtualizado.getEnderecoLocal()).isEqualTo("Novo endereço");
        assertThat(eventoAAtualizado.getLimiteMaximoConvidados()).isEqualTo(150);

        Evento eventoBInalterado = repositorio.buscarPorId(eventoB.getId()).orElseThrow();
        assertThat(eventoBInalterado.getNome()).isEqualTo("Casamento B");
        assertThat(eventoBInalterado.getData()).isEqualTo(LocalDate.of(2027, 8, 1));
        assertThat(eventoBInalterado.getEnderecoLocal()).isEqualTo("Salão XYZ");
        assertThat(eventoBInalterado.getLimiteMaximoConvidados()).isEqualTo(50);
    }
}
