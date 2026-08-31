package br.com.casamento.infrastructure.persistence;

import br.com.casamento.application.port.in.AtualizarEventoUseCase;
import br.com.casamento.application.port.in.BuscarEventoAtualUseCase;
import br.com.casamento.application.port.in.CriarEventoUseCase;
import br.com.casamento.application.port.out.EventoRepositoryPort;
import br.com.casamento.domain.model.Evento;
import br.com.casamento.infrastructure.web.EventoController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de integração real com Postgres via Testcontainers (mesma imagem do docker-compose.yml).
 * Cobre a lacuna deixada pelos testes de unidade: aqui não há fake nem mock — o Flyway aplica
 * a migration de verdade, o Hibernate valida o mapeamento de EventoJpaEntity contra o schema
 * real (ddl-auto: validate) e o wiring completo (controller -> casos de uso -> porta -> adapter)
 * é montado pelo Spring de verdade.
 *
 * Cada teste roda em uma transação que é revertida ao final (@Transactional em teste de
 * integração Spring), garantindo banco limpo entre os testes que dependem de contagem
 * (existeEvento / invariante de evento único).
 */
@SpringBootTest
@Testcontainers
@Transactional
class EventoRepositoryAdapterIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16");

    @Autowired
    private EventoRepositoryPort eventoRepositoryPort;

    @Autowired
    private EventoController eventoController;

    @Autowired
    private CriarEventoUseCase criarEvento;

    @Autowired
    private BuscarEventoAtualUseCase buscarEventoAtual;

    @Autowired
    private AtualizarEventoUseCase atualizarEvento;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final LocalDate DATA = LocalDate.of(2027, 6, 12);

    @Test
    void deveSubirContextoCompletoComWiringReal() {
        // Prova que o container Spring monta a cadeia real:
        // EventoController -> casos de uso -> EventoRepositoryPort -> EventoRepositoryAdapter.
        assertThat(eventoController).isNotNull();
        assertThat(criarEvento).isNotNull();
        assertThat(buscarEventoAtual).isNotNull();
        assertThat(atualizarEvento).isNotNull();
        assertThat(eventoRepositoryPort).isInstanceOf(EventoRepositoryAdapter.class);
    }

    @Test
    void flywayDeveAplicarV1EMapeamentoJpaDeveSerValido() {
        // Se a V1__create_evento.sql tivesse uma coluna com nome diferente do mapeamento em
        // EventoJpaEntity, o contexto já teria falhado a subir (ddl-auto: validate) antes de
        // chegar aqui. Confirmamos explicitamente que a migration foi registrada e a tabela existe
        // com as colunas esperadas.
        Integer migracoesAplicadas = jdbcTemplate.queryForObject(
                "select count(*) from flyway_schema_history where version = '1' and success = true",
                Integer.class
        );
        assertThat(migracoesAplicadas).isEqualTo(1);

        Integer colunaEnderecoLocal = jdbcTemplate.queryForObject(
                "select count(*) from information_schema.columns where table_name = 'evento' and column_name = 'endereco_local'",
                Integer.class
        );
        assertThat(colunaEnderecoLocal).isEqualTo(1);
    }

    @Test
    void existeEventoDeveRetornarFalseQuandoBancoVazio() {
        assertThat(eventoRepositoryPort.existeEvento()).isFalse();
    }

    @Test
    void existeEventoDeveRetornarTrueAposSalvar() {
        eventoRepositoryPort.salvar(Evento.novo("Casamento", DATA, "Salão de Festas ABC", 100));

        assertThat(eventoRepositoryPort.existeEvento()).isTrue();
    }

    @Test
    void deveFazerRoundTripCompletoPeloAdapter() {
        Evento novo = Evento.novo("Casamento Real via Testcontainers", DATA, "Salão de Festas ABC, 123", 150);

        Evento salvo = eventoRepositoryPort.salvar(novo);
        assertThat(salvo.getId()).isEqualTo(novo.getId());

        Optional<Evento> porAtual = eventoRepositoryPort.buscarAtual();
        Optional<Evento> porId = eventoRepositoryPort.buscarPorId(novo.getId());

        assertThat(porAtual).isPresent();
        assertThat(porId).isPresent();

        for (Evento lido : new Evento[]{porAtual.get(), porId.get()}) {
            assertThat(lido.getId()).isEqualTo(novo.getId());
            assertThat(lido.getNome()).isEqualTo("Casamento Real via Testcontainers");
            assertThat(lido.getData()).isEqualTo(DATA);
            assertThat(lido.getEnderecoLocal()).isEqualTo("Salão de Festas ABC, 123");
            assertThat(lido.getLimiteMaximoConvidados()).isEqualTo(150);
        }

        assertThat(eventoRepositoryPort.existeEvento()).isTrue();
    }

    @Test
    void buscarPorIdDeveRetornarVazioParaIdInexistente() {
        assertThat(eventoRepositoryPort.buscarPorId(UUID.randomUUID())).isEmpty();
    }
}
