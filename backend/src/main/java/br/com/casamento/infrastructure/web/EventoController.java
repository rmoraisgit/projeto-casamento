package br.com.casamento.infrastructure.web;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.port.in.AtualizarEventoUseCase;
import br.com.casamento.application.port.in.BuscarEventoAtualUseCase;
import br.com.casamento.application.port.in.CriarEventoUseCase;
import br.com.casamento.domain.model.Evento;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final CriarEventoUseCase criarEvento;
    private final BuscarEventoAtualUseCase buscarEventoAtual;
    private final AtualizarEventoUseCase atualizarEvento;

    public EventoController(CriarEventoUseCase criarEvento, BuscarEventoAtualUseCase buscarEventoAtual, AtualizarEventoUseCase atualizarEvento) {
        this.criarEvento = criarEvento;
        this.buscarEventoAtual = buscarEventoAtual;
        this.atualizarEvento = atualizarEvento;
    }

    @PostMapping
    public ResponseEntity<EventoResponse> criar(@Valid @RequestBody EventoRequest request) {
        Evento evento = criarEvento.executar(paraDados(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(EventoResponse.de(evento));
    }

    @GetMapping("/atual")
    public ResponseEntity<EventoResponse> buscarAtual() {
        Evento evento = buscarEventoAtual.executar();
        return ResponseEntity.ok(EventoResponse.de(evento));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventoResponse> atualizar(@PathVariable UUID id, @Valid @RequestBody EventoRequest request) {
        Evento evento = atualizarEvento.executar(id, paraDados(request));
        return ResponseEntity.ok(EventoResponse.de(evento));
    }

    private DadosEvento paraDados(EventoRequest request) {
        return new DadosEvento(request.nome(), request.data(), request.enderecoLocal(), request.limiteMaximoConvidados());
    }
}
