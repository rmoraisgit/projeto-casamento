CREATE TABLE evento (
    id UUID PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    data DATE NOT NULL,
    endereco_local VARCHAR(255) NOT NULL,
    limite_maximo_convidados INT NOT NULL
);
