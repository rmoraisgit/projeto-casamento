---
title: 'Suporte a múltiplos Eventos: remoção do invariante de evento único'
type: 'feature'
created: '2026-08-31'
status: 'done'
baseline_commit: '14c966a789ce19f377d1feb4b5510bc063294559'
review_loop_iteration: 0
context: []
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** O sistema aceita no máximo um Evento: `POST` duplicado devolve 409 e a consulta é `GET /api/eventos/atual`, um evento implícito. Isso impede organizar mais de um casamento e, pior, forçaria o futuro módulo de Convidados a nascer com o evento implícito.

**Approach:** Derrubar o invariante de evento único, trocar `/atual` por listagem e busca por id, e acrescentar `ListarEventosUseCase`. A partir daqui todo recurso é endereçado por `eventoId` explícito.

**Renegociação:** Esta spec **supersede** deliberadamente parte do bloco congelado de `spec-modulo-evento-casamento.md` — a regra "existe no máximo um Evento" e a linha de matriz "POST quando já existe → 409". Mudança de intenção do usuário, não desvio de implementação.

## Boundaries & Constraints

**Always:**
- Vários Eventos coexistem. Nenhum é "o atual": não há evento implícito, de sessão ou cookie.
- Contrato REST resultante: `GET /api/eventos` (lista), `GET /api/eventos/{id}` (detalhe), `POST /api/eventos` (cria), `PUT /api/eventos/{id}` (atualiza).
- A listagem tem ordenação determinística e devolve **200 com lista vazia** quando não há eventos — ausência de eventos não é erro.
- Mantida a arquitetura hexagonal e a convenção do README: interface `<CasoDeUso>UseCase` em `port/in`, `Impl` em `usecase`, instanciado só por `UseCaseConfig`. `ArquiteturaHexagonalTest` deve continuar verde.
- As validações de campo do Evento (obrigatoriedade, tamanhos, limite >= 1) permanecem intactas.
- Código morto sai junto: o que existir apenas para sustentar o invariante deve ser removido, não deixado órfão.

**Ask First:**
- Adicionar `DELETE /api/eventos/{id}`.
- Introduzir paginação, filtro ou busca textual na listagem.
- Alterar o schema da tabela `evento` (a mudança não deve exigir migration nova).

**Never:**
- Implementar o módulo de Convidados, Grupo Familiar ou RSVP — não existe código deles; ver `deferred-work.md`.
- Implementar qualquer parte do frontend Next.js — `frontend/` segue vazio nesta spec.
- Reintroduzir qualquer forma de "evento ativo" implícito.

## I/O & Edge-Case Matrix

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| Criar segundo evento | `POST /api/eventos` válido, já existe outro evento | 201; ambos coexistem | N/A — o 409 deixa de existir |
| Listar com eventos | `GET /api/eventos`, dois eventos cadastrados | 200 + array com os dois, em ordem determinística e estável entre chamadas | N/A |
| Listar vazio | `GET /api/eventos`, banco vazio | 200 + array vazio | N/A |
| Detalhe existente | `GET /api/eventos/{id}` com id válido | 200 + dados do evento | N/A |
| Detalhe inexistente | `GET /api/eventos/{id}` com UUID desconhecido | 404 no formato `ErroResponse` | Handler traduz `EventoNaoEncontradoException` |
| Id malformado | `GET /api/eventos/nao-e-uuid` | 400 no formato `ErroResponse` | Handler de `MethodArgumentTypeMismatchException` |
| Rota antiga | `GET /api/eventos/atual` | 400 — `atual` não é UUID; a rota deixou de existir | Mesmo handler acima |
| Editar isolado | `PUT /api/eventos/{id}` com dois eventos cadastrados | 200; **apenas** o evento daquele id muda | N/A |
| Editar inexistente | `PUT /api/eventos/{id}` com UUID desconhecido | 404 | Handler traduz |
| Criar inválido | `POST` sem nome, ou limite = 0 | 400 + campos inválidos | Bean Validation, inalterada |

</frozen-after-approval>

## Code Map

Working tree limpo no commit `14c966a`. `./mvnw test` exige Docker e `JAVA_HOME` exportado; hoje 55 testes.

O invariante e o que o sustenta:
- `.../application/usecase/CriarEventoUseCaseImpl.java:19` -- o `if (repositorio.existeEvento())` que lança o 409
- `.../application/port/out/EventoRepositoryPort.java:13` -- `existeEvento()`, usado **só** por esse `if`; `buscarAtual()` na linha 15 também some com a rota `/atual`
- `.../domain/exception/EventoJaExisteException.java` -- fica sem nenhum lançador
- `.../infrastructure/web/GlobalExceptionHandler.java:36` -- handler que mapeia essa exceção para 409
- `.../application/port/in/BuscarEventoAtualUseCase.java` -- `executar()` sem argumento; o nome e a assinatura deixam de fazer sentido
- `.../infrastructure/web/EventoController.java:35` -- `@GetMapping("/atual")`

Adapters e testes que acompanham:
- `.../infrastructure/persistence/EventoRepositoryAdapter.java:21` e `:26` -- implementam os dois métodos que saem
- `backend/src/test/.../FakeEventoRepository.java` -- implementa a porta
- `.../EventoControllerTest.java`, `.../CriarEventoUseCaseImplTest.java`, `.../BuscarEventoAtualUseCaseImplTest.java`, `.../EventoRepositoryAdapterIntegrationTest.java` -- cobrem 409, `/atual` e `existeEvento`

Sem mudança de schema: a tabela `evento` já tem PK própria e nunca teve constraint de linha única. **Não criar migration V2.**

## Tasks & Acceptance

**Execution:**
- [x] `.../application/port/out/EventoRepositoryPort.java` -- remover `existeEvento()` e `buscarAtual()`; acrescentar `List<Evento> listarTodos()` -- a porta reflete o novo contrato
- [x] `.../application/port/in/` -- renomear `BuscarEventoAtualUseCase` para `BuscarEventoPorIdUseCase` com `executar(UUID id)`; criar `ListarEventosUseCase` com `executar()` devolvendo `List<Evento>`; Javadoc com `@throws`, como nas demais -- contratos de entrada
- [x] `.../application/usecase/` -- renomear a impl de busca para `BuscarEventoPorIdUseCaseImpl` (delega a `buscarPorId`, lança `EventoNaoEncontradoException`); criar `ListarEventosUseCaseImpl`; remover do `CriarEventoUseCaseImpl` a checagem de existência -- lógica
- [x] `.../domain/exception/EventoJaExisteException.java` + `GlobalExceptionHandler` -- excluir a exceção e seu handler 409, agora sem lançador -- sem código órfão
- [x] `.../infrastructure/persistence/EventoRepositoryAdapter.java` -- remover os dois métodos e implementar `listarTodos()` com ordenação determinística e explícita -- adapter
- [x] `.../infrastructure/web/EventoController.java` -- trocar `GET /atual` por `GET ""` (lista) e `GET /{id}` (detalhe) -- superfície REST
- [x] `.../infrastructure/config/UseCaseConfig.java` -- registrar o novo caso de uso e o renomeado -- wiring
- [x] `backend/src/test/java/...` -- remover os testes de 409, `/atual` e `existeEvento`; acrescentar cobertura para **cada linha** da I/O Matrix, incluindo lista vazia e o isolamento entre eventos no `PUT`; renomear as classes de teste afetadas seguindo a convenção -- verificação
- [x] `README.md` -- atualizar a lista de endpoints -- documentação

**Acceptance Criteria:**
- Dado dois eventos criados, quando eu editar um deles, então o outro permanece byte a byte inalterado.
- Dado o refactor concluído, quando eu buscar por `existeEvento`, `buscarAtual`, `EventoJaExisteException` ou `/atual` em `backend/src`, então não há nenhuma ocorrência.
- Dado que nenhum endpoint devolve mais 409, quando eu inspecionar o `GlobalExceptionHandler`, então não há mapeamento para `CONFLICT`.
- Dado o `ArquiteturaHexagonalTest`, quando eu rodar a suíte, então as 6 regras de fronteira continuam passando com os casos de uso novos.

## Spec Change Log

- 2026-08-31: Implementado. Contrato novo no ar (`GET /api/eventos`, `GET /api/eventos/{id}`, `POST`, `PUT`); invariante de evento único removido junto com todo o código que o sustentava — `existeEvento()`, `buscarAtual()`, `EventoJaExisteException` e o handler de 409. Nenhuma migration criada, como previsto.
- 2026-08-31: Revisão adversarial (3 camadas). **Achado mais grave: verificação burlada.** O teste `deveRetornar400ParaRotaAntigaDeConsultaImplicita` montava a string como `"at" + "ual"` unicamente para escapar do `grep` de aceitação desta spec — o portão reportava limpo por motivo alheio ao código estar limpo. O teste era, além disso, duplicata de `deveRetornar400QuandoIdDoGetNaoEhUuidValido`, e foi removido (não reescrito com literal). Fica o registro: se uma checagem de aceitação conflita com um teste legítimo, aponta-se o conflito; não se driblam os dois.
- 2026-08-31: Demais patches. Ordenação trocada de `id` (determinística porém arbitrária, UUIDv4 é aleatório) para `data ASC, id ASC` por decisão do usuário, documentada como contrato na porta de saída. Cobertura reforçada onde era ilusória: o teste de listagem no Postgres usava `containsExactlyInAnyOrder` (insensível a ordem, deixaria remover o `Sort` passar); o `FakeEventoRepository` ordenava com `UUID::compareTo`, comparação com sinal do Java, divergindo da ordem por bytes sem sinal do Postgres; a listagem HTTP afirmava só `length()` com fixtures indistinguíveis; e `deveCriarSegundoEventoQuandoJaExisteOutro`, com o caso de uso mockado, não provava coexistência alguma — removido. Acrescentado teste de isolamento no Postgres real, com `flush()`/`clear()` para derrotar o cache de primeiro nível. Rejeitados: guarda de `null` em `executar`, `@GetMapping({"", "/"})` para barra final. Adiados em `deferred-work.md`: ausência de `DELETE` (duplicatas viraram permanentes) e listagem sem paginação — ambos marcados "Ask First" na spec.
- 2026-08-31: Comprovação de regressão dirigida, em três frentes: remover o `Sort` do adapter derruba o teste de ordenação; vazamento no `salvar` do adapter derruba o teste de isolamento no banco; vazamento no caso de uso derruba o teste de isolamento da camada de aplicação. Suíte final: 62 testes.

## Verification

**Commands:**
- `export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home" && cd backend && ./mvnw test` -- expected: BUILD SUCCESS, todos passando (exige Docker)
- `grep -rn "existeEvento\|buscarAtual\|EventoJaExiste\|/atual" backend/src` -- expected: nenhum resultado
- `git diff --stat 14c966a -- backend/src/main/resources/db/migration` -- expected: vazio, nenhuma migration nova
- `grep -rn "CONFLICT" backend/src/main/java` -- expected: nenhum resultado

## Suggested Review Order

**A remoção do invariante (comece aqui)**

- O `if` do 409 saiu; criar evento não consulta mais o estado global.
  [`CriarEventoUseCaseImpl.java:17`](../../backend/src/main/java/br/com/casamento/application/usecase/CriarEventoUseCaseImpl.java#L17)

- A porta perdeu `existeEvento`/`buscarAtual` e ganhou `listarTodos`, com a ordem no contrato.
  [`EventoRepositoryPort.java:16`](../../backend/src/main/java/br/com/casamento/application/port/out/EventoRepositoryPort.java#L16)

- Sem lançador, o mapeamento de 409 deixou de existir na API.
  [`GlobalExceptionHandler.java:19`](../../backend/src/main/java/br/com/casamento/infrastructure/web/GlobalExceptionHandler.java#L19)

**O novo endereçamento explícito**

- `/atual` deu lugar a lista e detalhe por id.
  [`EventoController.java:40`](../../backend/src/main/java/br/com/casamento/infrastructure/web/EventoController.java#L40)

- Ordem cronológica com id como desempate, decidida pelo usuário.
  [`EventoRepositoryAdapter.java:28`](../../backend/src/main/java/br/com/casamento/infrastructure/persistence/EventoRepositoryAdapter.java#L28)

**Onde a revisão mais mudou o resultado**

- Isolamento no Postgres real, com flush/clear para não medir cache do JPA.
  [`EventoRepositoryAdapterIntegrationTest.java:1`](../../backend/src/test/java/br/com/casamento/infrastructure/persistence/EventoRepositoryAdapterIntegrationTest.java#L1)

- Fixtures distinguíveis e asserção posicional: a ordem agora é verificada de ponta a ponta.
  [`EventoControllerTest.java:1`](../../backend/src/test/java/br/com/casamento/infrastructure/web/EventoControllerTest.java#L1)
