package br.com.casamento.application.dto;

import java.time.LocalDate;

/**
 * Dados de entrada dos casos de uso de criação e atualização do Evento. Tipo puro,
 * sem nenhuma dependência de framework.
 */
public record DadosEvento(String nome, LocalDate data, String enderecoLocal, int limiteMaximoConvidados) {
}
