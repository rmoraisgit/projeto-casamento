package br.com.casamento.infrastructure.persistence;

import br.com.casamento.application.port.in.AtualizarEventoUseCase;
import br.com.casamento.application.port.in.BuscarEventoPorIdUseCase;
import br.com.casamento.application.port.in.CriarEventoUseCase;
import br.com.casamento.application.port.in.ListarEventosUseCase;
import br.com.casamento.application.port.out.EventoRepositoryPort;
import br.com.casamento.domain.model.Evento;
import br.com.casamento.infrastructure.web.EventoController;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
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
import java.util.List;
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
 * integração Spring), garantindo banco limpo entre os testes.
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
    private ListarEventosUseCase listarEventos;

    @Autowired
    private BuscarEventoPorIdUseCase buscarEventoPorId;

    @Autowired
    private AtualizarEventoUseCase atualizarEvento;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    private static final LocalDate DATA = LocalDate.of(2027, 6, 12);

    @Test
    void deveSubirContextoCompletoComWiringReal() {
        // Prova que o container Spring monta a cadeia real:
        // EventoController -> casos de uso -> EventoRepositoryPort -> EventoRepositoryAdapter.
        assertThat(eventoController).isNotNull();
        assertThat(criarEvento).isNotNull();
        assertThat(listarEventos).isNotNull();
        assertThat(buscarEventoPorId).isNotNull();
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
    void listarTodosDeveRetornarVazioQuandoBancoVazio() {
        assertThat(eventoRepositoryPort.listarTodos()).isEmpty();
    }

    @Test
    void listarTodosDeveRespeitarAOrdemDoContratoNoPostgresReal() {
        // Duas datas coincidem de propósito para exercitar o desempate por id, e a ordem de
        // salvamento é embaralhada em relação à ordem esperada -- só a ordenação do adapter
        // (não a ordem de inserção) pode fazer este teste passar.
        UUID idMenorNoEmpate = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID idMaiorNoEmpate = UUID.fromString("00000000-0000-0000-0000-000000000002");

        Evento eventoTardio = new Evento(UUID.randomUUID(), "Tardio", LocalDate.of(2027, 8, 1), "Salão Tardio", 10);
        Evento eventoCedo = new Evento(UUID.randomUUID(), "Cedo", LocalDate.of(2027, 6, 1), "Salão Cedo", 20);
        Evento eventoEmpateMaior = new Evento(idMaiorNoEmpate, "Empate maior", LocalDate.of(2027, 7, 1), "Salão Empate", 30);
        Evento eventoEmpateMenor = new Evento(idMenorNoEmpate, "Empate menor", LocalDate.of(2027, 7, 1), "Salão Empate", 40);

        eventoRepositoryPort.salvar(eventoTardio);
        eventoRepositoryPort.salvar(eventoEmpateMaior);
        eventoRepositoryPort.salvar(eventoCedo);
        eventoRepositoryPort.salvar(eventoEmpateMenor);

        List<Evento> eventos = eventoRepositoryPort.listarTodos();

        assertThat(eventos).containsExactly(eventoCedo, eventoEmpateMenor, eventoEmpateMaior, eventoTardio);

        List<Evento> segundaChamada = eventoRepositoryPort.listarTodos();
        assertThat(segundaChamada).isEqualTo(eventos);
    }

    @Test
    void atualizarPeloAdapterDeveAlterarSomenteALinhaAlvoNoPostgresReal() {
        Evento eventoA = eventoRepositoryPort.salvar(Evento.novo("Casamento A", LocalDate.of(2027, 6, 12), "Salão ABC", 100));
        Evento eventoB = eventoRepositoryPort.salvar(Evento.novo("Casamento B", LocalDate.of(2027, 8, 1), "Salão XYZ", 50));

        Evento alvo = eventoRepositoryPort.buscarPorId(eventoA.getId()).orElseThrow();
        alvo.atualizar("Novo nome", LocalDate.of(2027, 7, 1), "Novo endereço", 150);
        eventoRepositoryPort.salvar(alvo);

        // Força a leitura ir ao banco de verdade, e não ao cache de 1º nível da persistence
        // context -- é isso que faria um UPDATE atingindo a linha errada passar despercebido.
        entityManager.flush();
        entityManager.clear();

        Evento eventoAAtualizado = eventoRepositoryPort.buscarPorId(eventoA.getId()).orElseThrow();
        assertThat(eventoAAtualizado.getNome()).isEqualTo("Novo nome");
        assertThat(eventoAAtualizado.getData()).isEqualTo(LocalDate.of(2027, 7, 1));
        assertThat(eventoAAtualizado.getEnderecoLocal()).isEqualTo("Novo endereço");
        assertThat(eventoAAtualizado.getLimiteMaximoConvidados()).isEqualTo(150);

        Evento eventoBInalterado = eventoRepositoryPort.buscarPorId(eventoB.getId()).orElseThrow();
        assertThat(eventoBInalterado.getNome()).isEqualTo("Casamento B");
        assertThat(eventoBInalterado.getData()).isEqualTo(LocalDate.of(2027, 8, 1));
        assertThat(eventoBInalterado.getEnderecoLocal()).isEqualTo("Salão XYZ");
        assertThat(eventoBInalterado.getLimiteMaximoConvidados()).isEqualTo(50);
    }

    @Test
    void deveFazerRoundTripCompletoPeloAdapter() {
        Evento novo = Evento.novo("Casamento Real via Testcontainers", DATA, "Salão de Festas ABC, 123", 150);

        Evento salvo = eventoRepositoryPort.salvar(novo);
        assertThat(salvo.getId()).isEqualTo(novo.getId());

        Optional<Evento> porId = eventoRepositoryPort.buscarPorId(novo.getId());

        assertThat(porId).isPresent();
        Evento lido = porId.get();
        assertThat(lido.getId()).isEqualTo(novo.getId());
        assertThat(lido.getNome()).isEqualTo("Casamento Real via Testcontainers");
        assertThat(lido.getData()).isEqualTo(DATA);
        assertThat(lido.getEnderecoLocal()).isEqualTo("Salão de Festas ABC, 123");
        assertThat(lido.getLimiteMaximoConvidados()).isEqualTo(150);
    }

    @Test
    void buscarPorIdDeveRetornarVazioParaIdInexistente() {
        assertThat(eventoRepositoryPort.buscarPorId(UUID.randomUUID())).isEmpty();
    }
}
