package br.com.casamento.infrastructure.web;

import br.com.casamento.domain.model.Evento;

import java.time.LocalDate;
import java.util.UUID;

public record EventoResponse(
        UUID id,
        String nome,
        LocalDate data,
        String enderecoLocal,
        int limiteMaximoConvidados
) {

    public static EventoResponse de(Evento evento) {
        return new EventoResponse(
                evento.getId(),
                evento.getNome(),
                evento.getData(),
                evento.getEnderecoLocal(),
                evento.getLimiteMaximoConvidados()
        );
    }
}
