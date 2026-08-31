package br.com.casamento.infrastructure.web;

import br.com.casamento.application.port.in.AtualizarEventoUseCase;
import br.com.casamento.application.port.in.BuscarEventoPorIdUseCase;
import br.com.casamento.application.port.in.CriarEventoUseCase;
import br.com.casamento.application.port.in.ListarEventosUseCase;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import br.com.casamento.domain.model.Evento;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventoController.class)
class EventoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CriarEventoUseCase criarEvento;

    @MockBean
    private ListarEventosUseCase listarEventos;

    @MockBean
    private BuscarEventoPorIdUseCase buscarEventoPorId;

    @MockBean
    private AtualizarEventoUseCase atualizarEvento;

    private static final LocalDate DATA = LocalDate.of(2027, 6, 12);

    private Evento eventoValido() {
        return new Evento(UUID.randomUUID(), "Casamento", DATA, "Salão de Festas ABC", 100);
    }

    private String jsonValido() throws Exception {
        return objectMapper.writeValueAsString(new EventoRequest("Casamento", DATA, "Salão de Festas ABC", 100));
    }

    // Criar evento -> 201
    @Test
    void deveCriarEventoComSucesso() throws Exception {
        Evento evento = eventoValido();
        when(criarEvento.executar(any())).thenReturn(evento);

        mockMvc.perform(post("/api/eventos")
                        .contentType("application/json")
                        .content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(evento.getId().toString()))
                .andExpect(jsonPath("$.nome").value("Casamento"))
                .andExpect(jsonPath("$.limiteMaximoConvidados").value(100));
    }

    // Criar sem nome -> 400
    @Test
    void deveRetornar400AoCriarSemNome() throws Exception {
        String json = objectMapper.writeValueAsString(new EventoRequest("   ", DATA, "Salão ABC", 100));

        mockMvc.perform(post("/api/eventos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(criarEvento);
    }

    // Campo obrigatório ausente (data) -> 400
    @Test
    void deveRetornar400QuandoDataAusente() throws Exception {
        String json = """
                {"nome":"Casamento","enderecoLocal":"Salão ABC","limiteMaximoConvidados":100}
                """;

        mockMvc.perform(post("/api/eventos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros").isNotEmpty());
    }

    // Campo obrigatório ausente (enderecoLocal) -> 400
    @Test
    void deveRetornar400QuandoEnderecoAusente() throws Exception {
        String json = """
                {"nome":"Casamento","data":"2027-06-12","limiteMaximoConvidados":100}
                """;

        mockMvc.perform(post("/api/eventos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros").isNotEmpty());
    }

    // Editar apagando o nome -> 400, evento permanece inalterado (caso de uso não é chamado)
    @Test
    void deveRetornar400AoEditarApagandoNome() throws Exception {
        UUID id = UUID.randomUUID();
        String json = objectMapper.writeValueAsString(new EventoRequest("", DATA, "Salão ABC", 100));

        mockMvc.perform(put("/api/eventos/{id}", id)
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(atualizarEvento);
    }

    // Limite inválido (0 ou negativo) -> 400
    @Test
    void deveRetornar400QuandoLimiteZero() throws Exception {
        String json = objectMapper.writeValueAsString(new EventoRequest("Casamento", DATA, "Salão ABC", 0));

        mockMvc.perform(post("/api/eventos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar400QuandoLimiteNegativo() throws Exception {
        String json = objectMapper.writeValueAsString(new EventoRequest("Casamento", DATA, "Salão ABC", -5));

        mockMvc.perform(post("/api/eventos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    // Listar com eventos -> 200 + array, itens distintos e ordem preservada
    @Test
    void deveListarEventosComSucesso() throws Exception {
        Evento evento1 = new Evento(UUID.randomUUID(), "Casamento A", LocalDate.of(2027, 6, 12), "Salão ABC", 100);
        Evento evento2 = new Evento(UUID.randomUUID(), "Casamento B", LocalDate.of(2027, 8, 1), "Salão XYZ", 50);
        when(listarEventos.executar()).thenReturn(List.of(evento1, evento2));

        mockMvc.perform(get("/api/eventos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(evento1.getId().toString()))
                .andExpect(jsonPath("$[0].nome").value("Casamento A"))
                .andExpect(jsonPath("$[1].id").value(evento2.getId().toString()))
                .andExpect(jsonPath("$[1].nome").value("Casamento B"));
    }

    // Listar vazio -> 200 + array vazio
    @Test
    void deveListarArrayVazioQuandoNaoHaEventos() throws Exception {
        when(listarEventos.executar()).thenReturn(List.of());

        mockMvc.perform(get("/api/eventos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // Consultar evento por id -> 200
    @Test
    void deveConsultarEventoPorId() throws Exception {
        Evento evento = eventoValido();
        when(buscarEventoPorId.executar(evento.getId())).thenReturn(evento);

        mockMvc.perform(get("/api/eventos/{id}", evento.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Casamento"));
    }

    // Consultar id inexistente -> 404
    @Test
    void deveRetornar404AoConsultarIdInexistente() throws Exception {
        UUID id = UUID.randomUUID();
        when(buscarEventoPorId.executar(id)).thenThrow(new EventoNaoEncontradoException());

        mockMvc.perform(get("/api/eventos/{id}", id))
                .andExpect(status().isNotFound());
    }

    // Editar evento -> 200
    @Test
    void deveEditarEventoComSucesso() throws Exception {
        UUID id = UUID.randomUUID();
        Evento atualizado = eventoValido();
        when(atualizarEvento.executar(eq(id), any())).thenReturn(atualizado);

        mockMvc.perform(put("/api/eventos/{id}", id)
                        .contentType("application/json")
                        .content(jsonValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Casamento"));
    }

    // Editar inexistente -> 404
    @Test
    void deveRetornar404AoEditarInexistente() throws Exception {
        UUID id = UUID.randomUUID();
        when(atualizarEvento.executar(eq(id), any())).thenThrow(new EventoNaoEncontradoException());

        mockMvc.perform(put("/api/eventos/{id}", id)
                        .contentType("application/json")
                        .content(jsonValido()))
                .andExpect(status().isNotFound());
    }

    // Nome com exatamente 120 caracteres -> aceito (201)
    @Test
    void deveAceitarNomeComExatamente120Caracteres() throws Exception {
        String nome = "A".repeat(120);
        Evento evento = new Evento(UUID.randomUUID(), nome, DATA, "Salão de Festas ABC", 100);
        when(criarEvento.executar(any())).thenReturn(evento);

        String json = objectMapper.writeValueAsString(new EventoRequest(nome, DATA, "Salão de Festas ABC", 100));

        mockMvc.perform(post("/api/eventos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isCreated());
    }

    // Nome com 121 caracteres -> 400
    @Test
    void deveRetornar400QuandoNomeExcede120Caracteres() throws Exception {
        String nome = "A".repeat(121);
        String json = objectMapper.writeValueAsString(new EventoRequest(nome, DATA, "Salão de Festas ABC", 100));

        mockMvc.perform(post("/api/eventos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(criarEvento);
    }

    // Endereço com exatamente 255 caracteres -> aceito (201)
    @Test
    void deveAceitarEnderecoComExatamente255Caracteres() throws Exception {
        String endereco = "A".repeat(255);
        Evento evento = new Evento(UUID.randomUUID(), "Casamento", DATA, endereco, 100);
        when(criarEvento.executar(any())).thenReturn(evento);

        String json = objectMapper.writeValueAsString(new EventoRequest("Casamento", DATA, endereco, 100));

        mockMvc.perform(post("/api/eventos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isCreated());
    }

    // Endereço com 256 caracteres -> 400
    @Test
    void deveRetornar400QuandoEnderecoExcede255Caracteres() throws Exception {
        String endereco = "A".repeat(256);
        String json = objectMapper.writeValueAsString(new EventoRequest("Casamento", DATA, endereco, 100));

        mockMvc.perform(post("/api/eventos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(criarEvento);
    }

    // JSON malformado -> 400 no formato ErroResponse
    @Test
    void deveRetornar400QuandoJsonMalformado() throws Exception {
        String jsonMalformado = "{ \"nome\": \"Casamento\", ";

        mockMvc.perform(post("/api/eventos")
                        .contentType("application/json")
                        .content(jsonMalformado))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").isNotEmpty());

        verifyNoInteractions(criarEvento);
    }

    // UUID inválido no path do GET -> 400 no formato ErroResponse
    @Test
    void deveRetornar400QuandoIdDoGetNaoEhUuidValido() throws Exception {
        mockMvc.perform(get("/api/eventos/{id}", "nao-e-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").isNotEmpty());

        verifyNoInteractions(buscarEventoPorId);
    }

    // UUID inválido no path do PUT -> 400 no formato ErroResponse
    @Test
    void deveRetornar400QuandoIdDoPutNaoEhUuidValido() throws Exception {
        mockMvc.perform(put("/api/eventos/{id}", "id-invalido")
                        .contentType("application/json")
                        .content(jsonValido()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").isNotEmpty());

        verifyNoInteractions(atualizarEvento);
    }
}
