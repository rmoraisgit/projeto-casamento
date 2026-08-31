package br.com.casamento.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "evento")
public class EventoJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(name = "data", nullable = false)
    private LocalDate data;

    @Column(name = "endereco_local", nullable = false, length = 255)
    private String enderecoLocal;

    @Column(name = "limite_maximo_convidados", nullable = false)
    private int limiteMaximoConvidados;

    protected EventoJpaEntity() {
        // exigido pelo JPA
    }

    public EventoJpaEntity(UUID id, String nome, LocalDate data, String enderecoLocal, int limiteMaximoConvidados) {
        this.id = id;
        this.nome = nome;
        this.data = data;
        this.enderecoLocal = enderecoLocal;
        this.limiteMaximoConvidados = limiteMaximoConvidados;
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
}
