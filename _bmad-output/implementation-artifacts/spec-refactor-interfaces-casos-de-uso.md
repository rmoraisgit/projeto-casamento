---
title: 'Interfaces para os casos de uso + separação port/in e port/out'
type: 'refactor'
created: '2026-08-31'
status: 'done'
baseline_commit: '3c098c560eeb31120d3092613a0f4056ba210b7f'
review_loop_iteration: 0
context: []
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** A `EventoController` depende das classes concretas dos casos de uso, e `application/port/` mistura o contrato de saída (repositório) sem nenhum contrato de entrada. O núcleo não declara o que oferece ao mundo externo.

**Approach:** Extrair uma interface por caso de uso em `application/port/in/`, renomear as classes concretas com sufixo `Impl` em `application/usecase/`, mover a porta de repositório para `application/port/out/` e fazer a controller depender só das interfaces. Refactor puro, sem mudança de comportamento.

## Boundaries & Constraints

**Always:**
- Nomenclatura fixada pelo usuário: interface `<CasoDeUso>UseCase`, implementação `<CasoDeUso>UseCaseImpl` (ex.: `AtualizarEventoUseCase` / `AtualizarEventoUseCaseImpl`).
- Interfaces de entrada em `application/port/in/`; implementações em `application/usecase/`; porta de repositório em `application/port/out/`.
- `EventoController` e `UseCaseConfig` referenciam **apenas** as interfaces — nenhuma menção a tipo `Impl` fora do `UseCaseConfig`, que é o único lugar autorizado a instanciar as implementações.
- `domain` e `application` continuam sem qualquer import de Spring, JPA ou Jackson.
- Comportamento externo idêntico: os três endpoints, seus códigos de status e corpos de resposta não mudam.
- Os 49 testes existentes continuam passando; ajustes neles devem ser só de tipo/import, nunca de expectativa.

**Ask First:**
- Alterar assinatura, nome ou semântica de qualquer método de caso de uso (hoje todos são `executar(...)`).
- Introduzir DTOs de entrada/saída novos ou mudar `DadosEvento`.
- Adicionar anotação de framework em `domain` ou `application`.

**Never:**
- Implementar o módulo de Convidados — não existe código dele no projeto; segue em `deferred-work.md`.
- Mudar regra de negócio, validação, schema, migration ou contrato REST.
- Trocar a estratégia de wiring (continua `@Bean` explícito em `UseCaseConfig`, mantendo `application` livre de anotações).

</frozen-after-approval>

## Code Map

Working tree limpo no commit `3c098c5`; branch `main`. `./mvnw test` exige Docker rodando (Testcontainers) e `JAVA_HOME` exportado — o JDK do Homebrew é keg-only.

Arquivos que mudam de nome ou pacote:
- `backend/src/main/java/br/com/casamento/application/usecase/{CriarEvento,BuscarEventoAtual,AtualizarEvento}.java` -- viram `*UseCaseImpl`, cada um implementando sua interface; método público é `executar(...)` em todos
- `backend/src/main/java/br/com/casamento/application/port/EventoRepositoryPort.java` -- move para `port/out/`; métodos `existeEvento`, `buscarAtual`, `buscarPorId`, `salvar`

Consumidores que precisam acompanhar:
- `.../infrastructure/config/UseCaseConfig.java` -- declara os três `@Bean`; passa a retornar tipos de interface
- `.../infrastructure/web/EventoController.java` -- três campos injetados via construtor, hoje tipados nas classes concretas
- `.../infrastructure/persistence/EventoRepositoryAdapter.java` -- implementa a porta movida (só muda o import)
- `backend/src/test/java/.../application/{CriarEvento,BuscarEventoAtual,AtualizarEvento}Test.java` e `FakeEventoRepository.java` -- constroem as classes concretas e implementam a porta
- `backend/src/test/java/.../infrastructure/web/EventoControllerTest.java` -- três `@MockBean` dos casos de uso, que passam a ser das interfaces

## Tasks & Acceptance

**Execution:**
- [x] `.../application/port/out/EventoRepositoryPort.java` -- mover do pacote `port` para `port/out` sem alterar a assinatura -- separa contrato de saída do de entrada
- [x] `.../application/port/in/{CriarEvento,BuscarEventoAtual,AtualizarEvento}UseCase.java` -- criar uma interface por caso de uso, declarando o `executar(...)` correspondente, com Javadoc curto do contrato -- contrato de entrada do núcleo
- [x] `.../application/usecase/{CriarEvento,BuscarEventoAtual,AtualizarEvento}UseCaseImpl.java` -- renomear as classes atuais, adicionar `implements` da interface e `@Override`; lógica inalterada -- implementações
- [x] `.../infrastructure/config/UseCaseConfig.java` -- métodos `@Bean` passam a declarar o tipo de retorno da interface, instanciando os `Impl` -- único ponto que conhece as concretas
- [x] `.../infrastructure/web/EventoController.java` -- campos e parâmetros do construtor tipados nas interfaces -- inverte a dependência
- [x] `.../infrastructure/persistence/EventoRepositoryAdapter.java` -- ajustar o import da porta movida -- acompanha o move
- [x] `backend/src/test/java/...` -- ajustar imports e tipos: testes de caso de uso instanciam os `Impl` declarando a variável como interface; `FakeEventoRepository` acompanha o novo pacote da porta; `@MockBean` do controller passa a mockar as interfaces -- só tipo e import, nenhuma expectativa alterada
- [x] `_bmad-output/implementation-artifacts/deferred-work.md` -- anexar nota registrando a convenção para o módulo de Convidados já nascer com interface + `Impl` -- decisão do usuário

**Acceptance Criteria:**
- Dado o refactor aplicado, quando eu rodar a suíte, então os 49 testes passam sem que nenhuma asserção tenha sido alterada.
- Dado que `EventoController` é a fronteira externa, quando eu procurar por `Impl` fora de `UseCaseConfig`, então não há nenhuma ocorrência em `src/main`.
- Dado o isolamento hexagonal, quando eu buscar imports de framework em `domain` e `application`, então não há nenhum resultado.
- Dado que o comportamento não muda, quando eu subir a aplicação, então os três endpoints respondem como antes do refactor.

## Spec Change Log

- 2026-08-31: Refactor implementado. Diff confirmado contra `3c098c5`: domínio, migration e DTOs de web intocados; nos testes mudaram apenas declarações de tipo e construtores, nenhuma asserção.
- 2026-08-31: Revisão adversarial (3 camadas; a de verification-gap não achou nada, correto para refactor sem comportamento novo). Patches aplicados: Javadoc completo nas três portas de entrada, declarando `@throws` e a semântica de substituição total no `atualizar`; `package-info.java` em `port/in` e `port/out`; classes de teste renomeadas para `*UseCaseImplTest`, acompanhando os sujeitos; convenção movida do `deferred-work.md` para a seção "Convenções da arquitetura" do README, porque decisão permanente não pertence a arquivo de trabalho pendente. Rejeitados: `@FunctionalInterface` (travaria o contrato sem ganho), `@MockitoBean` (inexistente no Spring Boot 3.3.4), renomear o pacote `usecase` (subjetivo), guardas de `null` nas portas (único chamador é a controller com `@Valid`). Adiado: expor DTO de saída em vez da entidade mutável `Evento` — mudança de encapsulamento maior que este refactor.
- 2026-08-31: ArchUnit adicionado a pedido do usuário (`ArquiteturaHexagonalTest`, 6 regras), convertendo os critérios de aceite de `grep` manual em teste automatizado. Suíte passa de 49 para 55 testes. Comprovado por regressão dirigida: controller dependendo de `CriarEventoUseCaseImpl` e `@Component` na entidade de domínio derrubam o build. Limitação descoberta e documentada no próprio teste: o ArchUnit lê bytecode, então `import` não utilizado não é detectado — só uso efetivo do tipo.

## Verification

**Commands:**
- `export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home" && cd backend && ./mvnw test` -- expected: BUILD SUCCESS, 55 testes (exige Docker rodando)
- `grep -rn "Impl" backend/src/main/java --include=*.java | grep -v UseCaseConfig | grep -v "class .*Impl"` -- expected: nenhum resultado
- `grep -rE "org.springframework|jakarta.persistence|com.fasterxml" backend/src/main/java/br/com/casamento/domain backend/src/main/java/br/com/casamento/application` -- expected: nenhum resultado
- `git diff --stat 3c098c5` -- expected: apenas os arquivos listados no Code Map, sem mudança em migration, DTOs de web ou domínio

## Suggested Review Order

**A fronteira criada (comece aqui)**

- O contrato publicado: `@throws` explícito é o que torna a porta reutilizável por outro adapter.
  [`CriarEventoUseCase.java:11`](../../backend/src/main/java/br/com/casamento/application/port/in/CriarEventoUseCase.java#L11)

- Único ponto que conhece os tipos concretos; `@Bean` declara o tipo da interface.
  [`UseCaseConfig.java:20`](../../backend/src/main/java/br/com/casamento/infrastructure/config/UseCaseConfig.java#L20)

- A inversão em si: campos e construtor tipados nas portas.
  [`EventoController.java:19`](../../backend/src/main/java/br/com/casamento/infrastructure/web/EventoController.java#L19)

**O que impede a fronteira de apodrecer**

- Seis regras ArchUnit; comprovadas por regressão dirigida.
  [`ArquiteturaHexagonalTest.java:29`](../../backend/src/test/java/br/com/casamento/ArquiteturaHexagonalTest.java#L29)

- Significado arquitetural dentro do código, não só na spec.
  [`package-info.java:1`](../../backend/src/main/java/br/com/casamento/application/port/in/package-info.java#L1)

**Periféricos**

- Implementação inalterada; só ganhou `implements` e `@Override`.
  [`CriarEventoUseCaseImpl.java:9`](../../backend/src/main/java/br/com/casamento/application/usecase/CriarEventoUseCaseImpl.java#L9)

- Convenção documentada onde um novo contribuidor vai procurar.
  [`README.md:11`](../../README.md#L11)
