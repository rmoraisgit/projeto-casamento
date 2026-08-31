package br.com.casamento.infrastructure.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EventoRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        String nome,

        @NotNull(message = "A data é obrigatória")
        LocalDate data,

        @NotBlank(message = "O endereço do local é obrigatório")
        @Size(max = 255, message = "O endereço do local deve ter no máximo 255 caracteres")
        String enderecoLocal,

        @NotNull(message = "O limite máximo de convidados é obrigatório")
        @Min(value = 1, message = "O limite máximo de convidados deve ser maior ou igual a 1")
        Integer limiteMaximoConvidados
) {
}
