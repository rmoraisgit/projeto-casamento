package br.com.casamento.domain.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidade de domínio pura (sem framework) representando o único Evento (casamento).
 */
public class Evento {

    private final UUID id;
    private String nome;
    private LocalDate data;
    private String enderecoLocal;
    private int limiteMaximoConvidados;

    public Evento(UUID id, String nome, LocalDate data, String enderecoLocal, int limiteMaximoConvidados) {
        validar(nome, data, enderecoLocal, limiteMaximoConvidados);
        this.id = Objects.requireNonNull(id, "id é obrigatório");
        this.nome = nome.trim();
        this.data = data;
        this.enderecoLocal = enderecoLocal.trim();
        this.limiteMaximoConvidados = limiteMaximoConvidados;
    }

    public static Evento novo(String nome, LocalDate data, String enderecoLocal, int limiteMaximoConvidados) {
        return new Evento(UUID.randomUUID(), nome, data, enderecoLocal, limiteMaximoConvidados);
    }

    public void atualizar(String nome, LocalDate data, String enderecoLocal, int limiteMaximoConvidados) {
        validar(nome, data, enderecoLocal, limiteMaximoConvidados);
        this.nome = nome.trim();
        this.data = data;
        this.enderecoLocal = enderecoLocal.trim();
        this.limiteMaximoConvidados = limiteMaximoConvidados;
    }

    private static final int TAMANHO_MAXIMO_NOME = 120;
    private static final int TAMANHO_MAXIMO_ENDERECO_LOCAL = 255;

    private static void validar(String nome, LocalDate data, String enderecoLocal, int limiteMaximoConvidados) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do evento é obrigatório");
        }
        if (nome.trim().length() > TAMANHO_MAXIMO_NOME) {
            throw new IllegalArgumentException("O nome deve ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres");
        }
        if (data == null) {
            throw new IllegalArgumentException("A data do evento é obrigatória");
        }
        if (enderecoLocal == null || enderecoLocal.isBlank()) {
            throw new IllegalArgumentException("O endereço do local é obrigatório");
        }
        if (enderecoLocal.trim().length() > TAMANHO_MAXIMO_ENDERECO_LOCAL) {
            throw new IllegalArgumentException("O endereço do local deve ter no máximo " + TAMANHO_MAXIMO_ENDERECO_LOCAL + " caracteres");
        }
        if (limiteMaximoConvidados < 1) {
            throw new IllegalArgumentException("O limite máximo de convidados deve ser maior ou igual a 1");
        }
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public LocalDate getData() {
        return data;
    }

    public String getEnderecoLocal() {
        return enderecoLocal;
    }

    public int getLimiteMaximoConvidados() {
        return limiteMaximoConvidados;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Evento evento)) return false;
        return id.equals(evento.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
