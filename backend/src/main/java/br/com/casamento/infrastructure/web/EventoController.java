package br.com.casamento.infrastructure.web;

import br.com.casamento.application.dto.DadosEvento;
import br.com.casamento.application.usecase.AtualizarEvento;
import br.com.casamento.application.usecase.BuscarEventoAtual;
import br.com.casamento.application.usecase.CriarEvento;
import br.com.casamento.domain.model.Evento;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final CriarEvento criarEvento;
    private final BuscarEventoAtual buscarEventoAtual;
    private final AtualizarEvento atualizarEvento;

    public EventoController(CriarEvento criarEvento, BuscarEventoAtual buscarEventoAtual, AtualizarEvento atualizarEvento) {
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
