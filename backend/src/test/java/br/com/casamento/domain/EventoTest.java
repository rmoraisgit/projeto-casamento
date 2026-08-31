package br.com.casamento.domain;

import br.com.casamento.domain.model.Evento;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventoTest {

    private static final UUID ID = UUID.randomUUID();
    private static final LocalDate DATA = LocalDate.of(2027, 6, 12);

    @Test
    void deveCriarEventoValido() {
        Evento evento = new Evento(ID, "Casamento", DATA, "Salão de Festas ABC", 100);

        assertThat(evento.getId()).isEqualTo(ID);
        assertThat(evento.getNome()).isEqualTo("Casamento");
        assertThat(evento.getData()).isEqualTo(DATA);
        assertThat(evento.getEnderecoLocal()).isEqualTo("Salão de Festas ABC");
        assertThat(evento.getLimiteMaximoConvidados()).isEqualTo(100);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void deveRejeitarNomeInvalido(String nomeInvalido) {
        assertThatThrownBy(() -> new Evento(ID, nomeInvalido, DATA, "Endereço", 10))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveRejeitarDataNula() {
        assertThatThrownBy(() -> new Evento(ID, "Casamento", null, "Endereço", 10))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void deveRejeitarEnderecoInvalido(String enderecoInvalido) {
        assertThatThrownBy(() -> new Evento(ID, "Casamento", DATA, enderecoInvalido, 10))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10})
    void deveRejeitarLimiteMenorQueUm(int limiteInvalido) {
        assertThatThrownBy(() -> new Evento(ID, "Casamento", DATA, "Endereço", limiteInvalido))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveAtualizarDadosValidos() {
        Evento evento = new Evento(ID, "Casamento", DATA, "Endereço", 10);

        evento.atualizar("Novo nome", DATA.plusDays(1), "Novo endereço", 50);

        assertThat(evento.getNome()).isEqualTo("Novo nome");
        assertThat(evento.getData()).isEqualTo(DATA.plusDays(1));
        assertThat(evento.getEnderecoLocal()).isEqualTo("Novo endereço");
        assertThat(evento.getLimiteMaximoConvidados()).isEqualTo(50);
    }

    @Test
    void naoDeveAtualizarComNomeInvalido() {
        Evento evento = new Evento(ID, "Casamento", DATA, "Endereço", 10);

        assertThatThrownBy(() -> evento.atualizar("", DATA, "Endereço", 10))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(evento.getNome()).isEqualTo("Casamento");
    }

    @Test
    void deveAceitarNomeComExatamente120Caracteres() {
        String nome = "A".repeat(120);

        Evento evento = new Evento(ID, nome, DATA, "Endereço", 10);

        assertThat(evento.getNome()).hasSize(120);
    }

    @Test
    void deveRejeitarNomeComMaisDe120Caracteres() {
        String nome = "A".repeat(121);

        assertThatThrownBy(() -> new Evento(ID, nome, DATA, "Endereço", 10))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveAceitarNomeQueCabeApenasAposTrim() {
        String nome = " " + "A".repeat(120) + " ";

        Evento evento = new Evento(ID, nome, DATA, "Endereço", 10);

        assertThat(evento.getNome()).hasSize(120);
    }

    @Test
    void deveAceitarEnderecoComExatamente255Caracteres() {
        String endereco = "A".repeat(255);

        Evento evento = new Evento(ID, "Casamento", DATA, endereco, 10);

        assertThat(evento.getEnderecoLocal()).hasSize(255);
    }

    @Test
    void deveRejeitarEnderecoComMaisDe255Caracteres() {
        String endereco = "A".repeat(256);

        assertThatThrownBy(() -> new Evento(ID, "Casamento", DATA, endereco, 10))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
