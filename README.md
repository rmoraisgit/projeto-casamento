# Projeto Casamento

Monorepo do sistema de organização de casamento. Nesta etapa: banco de dados via Docker e API REST do módulo **Evento** (Spring Boot, arquitetura hexagonal).

## Estrutura

- `backend/` -- API Java 21 + Spring Boot 3.x (hexagonal: `domain`, `application`, `infrastructure`)
- `frontend/` -- reservado para a próxima spec (Next.js)
- `docker-compose.yml` -- serviço `db` (PostgreSQL 16)

## Convenções da arquitetura

O núcleo (`domain` e `application`) não importa framework algum — nem Spring, nem JPA, nem
Jackson. Tudo que é framework vive em `infrastructure`. As regras abaixo **não são só convenção**:
`ArquiteturaHexagonalTest` as verifica com ArchUnit e quebra o build quando furadas.

```
application/
  port/in/    <CasoDeUso>UseCase.java       interface: o que o núcleo oferece
  port/out/   <Recurso>RepositoryPort.java  interface: o que o núcleo exige
  usecase/    <CasoDeUso>UseCaseImpl.java   implementação da porta de entrada
```

- Adapters dependem **sempre** da interface, nunca do tipo concreto.
- `infrastructure/config/UseCaseConfig` é o único lugar que menciona tipos `Impl`: ele declara
  os casos de uso como `@Bean`, e é isso que mantém `application` livre de anotações.
- Novos módulos (Convidados, por exemplo) devem nascer seguindo esse mesmo padrão.

## Pré-requisitos

- Docker + Docker Compose
- JDK 21 (no macOS via Homebrew: `brew install openjdk@21`, que é *keg-only*)

## Como rodar

1. Suba o banco de dados:

   ```bash
   docker compose up -d db
   ```

2. Exporte o `JAVA_HOME` (necessário porque o `openjdk@21` do Homebrew é keg-only):

   ```bash
   export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home"
   ```

3. Rode os testes:

   ```bash
   cd backend
   ./mvnw test
   ```

4. Suba a API:

   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```

   A aplicação sobe em `http://localhost:8080` e o Flyway aplica as migrations automaticamente. CORS liberado para `http://localhost:3000` (frontend).

## Endpoints

- `POST /api/eventos` -- cria um evento
- `GET /api/eventos` -- lista todos os eventos cadastrados
- `GET /api/eventos/{id}` -- consulta um evento pelo id
- `PUT /api/eventos/{id}` -- edita um evento
