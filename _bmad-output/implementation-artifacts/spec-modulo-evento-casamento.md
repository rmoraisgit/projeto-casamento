---
title: 'Módulo Evento (Casamento) — API backend + scaffolding do monorepo'
type: 'feature'
created: '2026-08-31'
status: 'done'
baseline_commit: '4b825dc642cb6eb9a060e54bf8d69288fbee4904' # árvore vazia: repositório sem commits no início da implementação
review_loop_iteration: 0
context: []
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Não existe onde registrar os dados básicos do casamento (data, local, capacidade), e sem essa entidade não há onde ancorar a lista de convidados, que é o módulo seguinte.

**Approach:** Criar a raiz do monorepo com PostgreSQL em Docker e entregar a API REST do Evento único em Spring Boot hexagonal: criar, consultar e editar nome, data, endereço do local e limite máximo de convidados.

## Boundaries & Constraints

**Always:**
- Java 21 + Maven + Spring Boot 3.x em arquitetura hexagonal: `domain` e `application` sem nenhum import de Spring, JPA ou Jackson; framework só em `infrastructure`. O acesso a dados passa por uma porta de saída implementada por adapter.
- Existe **no máximo um Evento** (uso pessoal, um casamento só); o invariante é garantido pelo backend.
- `nome`, `data`, `enderecoLocal` e `limiteMaximoConvidados` são **todos obrigatórios**; `nome` não pode ser vazio nem só espaços; o limite deve ser >= 1.
- Schema criado por migration Flyway versionada, com `ddl-auto: validate` — nunca `update`.
- Toda regra de negócio vem acompanhada de teste automatizado.
- O monorepo já deve reservar a pasta `frontend/` e liberar CORS para `http://localhost:3000`, porque a UI é a próxima spec.

**Ask First:**
- Adicionar autenticação, multiusuário ou login.
- Trocar PostgreSQL/Docker por outro banco.
- Introduzir exclusão do Evento (`DELETE`) ou permitir mais de um evento.

**Never:**
- Implementar o frontend Next.js — é a próxima spec (ver `deferred-work.md`).
- Convidados, Grupo Familiar ou RSVP — spec posterior.
- Fornecedores, Financeiro, Cronograma, Admin, deploy, CI/CD, e-mail ou notificações.

## I/O & Edge-Case Matrix

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| Criar evento | `POST /api/eventos` válido, nenhum evento existe | 201 + corpo com `id` (UUID) e campos salvos | N/A |
| Criar sem nome | `POST /api/eventos` com `nome` ausente, `null`, vazio ou só espaços | 400 informando que o nome é obrigatório | Bean Validation (`@NotBlank`) no DTO **e** no construtor do domínio |
| Criar quando já existe | `POST /api/eventos`, já há evento | 409 + "Já existe um evento cadastrado" | Caso de uso lança exceção; handler traduz |
| Campo obrigatório ausente | `POST`/`PUT` sem `data` ou sem `enderecoLocal` | 400 + lista de campos inválidos | Bean Validation no DTO |
| Editar apagando o nome | `PUT /api/eventos/{id}` com `nome` vazio | 400; evento permanece inalterado no banco | Validação impede a atualização |
| Limite inválido | `limiteMaximoConvidados` = 0 ou negativo | 400 informando que o limite deve ser >= 1 | Validado no DTO **e** no construtor do domínio |
| Consultar evento | `GET /api/eventos/atual`, evento cadastrado | 200 + dados do evento | N/A |
| Consultar sem evento | `GET /api/eventos/atual`, banco vazio | 404 | Handler traduz ausência para 404 |
| Editar evento | `PUT /api/eventos/{id}` com id existente e payload válido | 200 + dados atualizados persistidos | N/A |
| Editar inexistente | `PUT /api/eventos/{id}` com UUID desconhecido | 404 | Handler traduz para 404 |

</frozen-after-approval>

## Code Map

Repositório **vazio** (greenfield): existem apenas `_bmad/`, `_bmad-output/` e `.claude/`. Nada a reaproveitar, nenhum arquivo read-only. Git inicializado na raiz do projeto, branch `main`, sem commits.

Ambiente já verificado nesta máquina: Docker 29.6.2 + Compose v5.3.1; JDK 21.0.12 instalado via Homebrew — é **keg-only**, então `JAVA_HOME` precisa ser exportado como `$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home` antes de qualquer comando Maven. Não há `mvn` no PATH: gere e use o Maven Wrapper (`./mvnw`).

Estrutura alvo, pacote base `br.com.casamento`:
- `backend/src/main/java/br/com/casamento/{domain,application,infrastructure}` -- as três camadas hexagonais
- `docker-compose.yml` na raiz -- serviço `db`

## Tasks & Acceptance

**Execution:**
- [x] `.gitignore`, `README.md` -- ignores de Java/Maven/Node/Next e instruções de execução (subir o Docker, exportar `JAVA_HOME`, rodar o backend) -- raiz utilizável
- [x] `docker-compose.yml` -- serviço `db` PostgreSQL 16, database `casamento`, porta 5432, volume nomeado -- banco local da stack
- [x] `backend/pom.xml` + `backend/mvnw*` -- Java 21, Spring Boot 3.x, deps: web, validation, data-jpa, flyway-core, flyway-database-postgresql, postgresql, test -- base do build
- [x] `backend/src/main/resources/application.yml` + `db/migration/V1__create_evento.sql` -- datasource do Docker, `ddl-auto: validate`, tabela `evento` (id uuid PK, nome varchar(120) not null, data date not null, endereco_local varchar(255) not null, limite_maximo_convidados int not null) -- schema versionado
- [x] `.../domain/model/Evento.java` + `.../domain/exception/` -- entidade pura validando no construtor a obrigatoriedade de nome (não-branco), data e endereço, e limite >= 1, com método de atualização; `EventoNaoEncontradoException` e `EventoJaExisteException` -- núcleo das regras
- [x] `.../application/` -- porta `EventoRepositoryPort` (buscarAtual, existeEvento, buscarPorId, salvar) e casos de uso Criar/Buscar/Atualizar -- orquestração sem framework
- [x] `.../infrastructure/persistence/` -- `EventoJpaEntity`, repositório Spring Data e adapter implementando a porta, convertendo entidade↔domínio -- isolamento do JPA
- [x] `.../infrastructure/web/` -- `EventoController` (POST `/api/eventos`, GET `/api/eventos/atual`, PUT `/api/eventos/{id}`), DTOs com Bean Validation, `GlobalExceptionHandler` mapeando 400/404/409 e config de CORS para `http://localhost:3000` -- superfície REST
- [x] `.../CasamentoApplication.java` + classe de configuração declarando os casos de uso como beans -- ponto de entrada sem anotar a camada de aplicação
- [x] `backend/src/test/java/...` -- testes de domínio (validações), de casos de uso com fake da porta, e de controller com MockMvc cobrindo **cada linha** da I/O Matrix -- verificação exigida pela matriz

**Acceptance Criteria:**
- Dado o repositório limpo, quando eu subir o `docker-compose` e iniciar o backend, então o Flyway aplica a V1 e a aplicação sobe sem erro.
- Dado que nenhuma classe de `domain` ou `application` importa `org.springframework`, `jakarta.persistence` ou `com.fasterxml`, quando eu inspecionar os imports, então a separação hexagonal está preservada.
- Dado o backend rodando, quando eu criar o evento e reiniciar a aplicação, então `GET /api/eventos/atual` continua devolvendo os dados persistidos.

## Spec Change Log

- 2026-08-31: **PARCIALMENTE SUPERSEDED** por `spec-multiplos-eventos.md`. O usuário renegociou o bloco congelado: o sistema passa a suportar múltiplos eventos. Deixam de valer a regra "existe no máximo um Evento", a linha de matriz "Criar quando já existe → 409" e a rota `GET /api/eventos/atual`. Tudo o mais desta spec (validações de campo, arquitetura hexagonal, Flyway, contrato de erro) continua vigente. O bloco congelado acima foi preservado como registro histórico da intenção original — consulte a spec nova para o contrato atual.
- 2026-08-31: Implementação concluída (monorepo + API do módulo Evento). Todas as tasks marcadas como feitas; 32 testes automatizados passando (`./mvnw test`); verificado manualmente via `curl` cada linha da I/O Matrix; confirmado boot limpo com Flyway aplicando V1 e persistência sobrevivendo a reinício da aplicação; `grep` de isolamento hexagonal sem resultados.

- 2026-08-31: Revisão adversarial (3 camadas). Patches aplicados: validação de tamanho de `nome` (120) e `enderecoLocal` (255) no DTO e no domínio — antes, entrada longa virava 500 em vez de 400; handlers para `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException` e catch-all `Exception` sem vazar `getMessage()`; `CorsConfig` com `String[]` e default no placeholder; ordenação determinística em `buscarAtual()`; remoção de regra morta no `.gitignore`. Rejeitados: concorrência/`@Version`/`@Transactional` (enforcement em aplicação é decisão registrada nas Design Notes; consequência nula em uso pessoal single-user), `@MockitoBean` (inexistente no Spring Boot 3.3.4), CI/OpenAPI/actuator/credenciais em env (fora do **Never**), data futura e teto de convidados (regras não solicitadas).
- 2026-08-31: Lacuna de verificação fechada a pedido do usuário. A camada de persistência não tinha teste algum — adapter, mapeamento JPA, migration Flyway e wiring do Spring passavam despercebidos pela suíte. Adicionado `EventoRepositoryAdapterIntegrationTest` com Testcontainers + `@ServiceConnection` e `src/test/resources/application.yml` isolando o datasource. Cuidado registrado: o arquivo nasceu como `*IT.java` e **não era executado** pelo Surefire (que só coleta `*Test.java`) — renomeado. Testcontainers fixado em 1.21.3 e `api.version=1.41` no surefire, porque o docker-java negocia API 1.32 e o Docker 29 exige no mínimo 1.40. Comprovado por regressão dirigida: renomear coluna na migration e inverter `existeEvento()` fazem o build falhar.

## Design Notes

O invariante "no máximo um evento" fica no caso de uso `CriarEvento`, consultando a porta antes de salvar — e não em constraint de banco — para permanecer testável sem infraestrutura:

```java
public Evento executar(DadosEvento dados) {
    if (repositorio.existeEvento()) {
        throw new EventoJaExisteException();
    }
    return repositorio.salvar(new Evento(dados));
}
```

A validação do limite existe em duas camadas com propósitos distintos: Bean Validation no DTO devolve 400 amigável ao cliente; o construtor do domínio garante que nenhum `Evento` inválido exista, mesmo criado por outro adapter.

## Verification

**Commands:**
- `docker compose up -d db` -- expected: container PostgreSQL saudável
- `export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home" && cd backend && ./mvnw test` -- expected: BUILD SUCCESS, 49 testes passando (exige Docker rodando: o teste de integração sobe um Postgres 16 via Testcontainers)
- `cd backend && ./mvnw spring-boot:run` -- expected: sobe na 8080, Flyway aplica V1 sem erro
- `grep -rE "org.springframework|jakarta.persistence|com.fasterxml" backend/src/main/java/br/com/casamento/domain backend/src/main/java/br/com/casamento/application` -- expected: nenhum resultado

## Suggested Review Order

**Regras de negócio (comece aqui)**

- Entrada do desenho: entidade pura, sem framework, valida tudo no construtor.
  [`Evento.java:42`](../../backend/src/main/java/br/com/casamento/domain/model/Evento.java#L42)

- O invariante "um casamento só" vive aqui, não em constraint de banco.
  [`CriarEvento.java:16`](../../backend/src/main/java/br/com/casamento/application/usecase/CriarEvento.java#L16)

- A porta de saída que mantém a aplicação ignorante de JPA.
  [`EventoRepositoryPort.java:13`](../../backend/src/main/java/br/com/casamento/application/port/EventoRepositoryPort.java#L13)

**Superfície REST**

- Os três endpoints do contrato congelado na I/O Matrix.
  [`EventoController.java:29`](../../backend/src/main/java/br/com/casamento/infrastructure/web/EventoController.java#L29)

- Traduz exceções de domínio em 400/404/409; catch-all não vaza mensagem interna.
  [`GlobalExceptionHandler.java:61`](../../backend/src/main/java/br/com/casamento/infrastructure/web/GlobalExceptionHandler.java#L61)

**Persistência**

- Converte entidade↔domínio; ordenação explícita evita linha indeterminada.
  [`EventoRepositoryAdapter.java:27`](../../backend/src/main/java/br/com/casamento/infrastructure/persistence/EventoRepositoryAdapter.java#L27)

- Schema versionado; drift contra a entidade quebra o build.
  [`V1__create_evento.sql:1`](../../backend/src/main/resources/db/migration/V1__create_evento.sql#L1)

**Testes e configuração**

- Postgres real via Testcontainers: valida migration, mapeamento e wiring.
  [`EventoRepositoryAdapterIntegrationTest.java:36`](../../backend/src/test/java/br/com/casamento/infrastructure/persistence/EventoRepositoryAdapterIntegrationTest.java#L36)

- Fixa a API do Docker: o padrão 1.32 do docker-java é recusado pelo Docker 29.
  [`pom.xml:101`](../../backend/pom.xml#L101)
