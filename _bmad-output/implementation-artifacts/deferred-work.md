# Trabalho Adiado

- source_spec: none
  summary: Módulo Lista de Convidados — convidados vinculados ao evento, Grupo Familiar opcional com filtro, RSVP de 3 estados (pendente/confirmado/recusado), remoção e indicador de uso do limite. RESTRIÇÃO OBRIGATÓRIA: todas as rotas devem ser aninhadas sob o evento (`/api/eventos/{eventoId}/convidados`), com o eventoId vindo do path, repassado explicitamente Controller -> UseCase -> Repository (`WHERE evento_id = ?`). O mesmo vale para GrupoFamiliar, que deve referenciar o Evento explicitamente. Nenhum "evento ativo" implícito, de sessão ou cookie.
  evidence: Separado da intenção inicial no multi-goal check do bmad-build. Depende da entidade Evento e do campo limiteMaximoConvidados entregues na primeira spec; juntos excederiam a faixa de 900–1600 tokens do SCOPE STANDARD. A restrição de escopo por eventoId foi acrescentada quando o usuário decidiu suportar múltiplos eventos: construir o módulo depois dessa mudança faz ele nascer correto, em vez de nascer implícito e precisar ser corrigido.

- source_spec: `_bmad-output/implementation-artifacts/spec-modulo-evento-casamento.md`
  summary: Frontend Next.js — scaffold do app e client tipado da API REST. Com múltiplos eventos, o ponto de entrada passa a ser a tela de listagem `/eventos`, de onde se navega para o detalhe/edição de um evento e, quando o módulo existir, para `/eventos/[eventoId]/convidados`. Nenhuma tela pode assumir "o" evento implicitamente.
  evidence: Spec original ficou em ~2.000 tokens, acima do teto de 1.600 do SCOPE STANDARD. Escopo revisto quando o usuário decidiu suportar múltiplos eventos: a antiga página inicial de evento único deixou de fazer sentido antes mesmo de ser construída.

- source_spec: `_bmad-output/implementation-artifacts/spec-refactor-interfaces-casos-de-uso.md`
  summary: Ao implementar o módulo de Convidados, seguir a convenção de arquitetura já documentada na seção "Convenções da arquitetura" do README e verificada por `ArquiteturaHexagonalTest` (ArchUnit).
  evidence: Decisão do usuário registrada nos Boundaries & Constraints da spec de refactor. A convenção em si vive no README e nos testes de arquitetura, não aqui — este item é apenas o lembrete de aplicá-la ao módulo futuro, e pode ser riscado quando Convidados for implementado.

- source_spec: `_bmad-output/implementation-artifacts/spec-refactor-interfaces-casos-de-uso.md`
  summary: Portas de entrada devolvem a entidade de domínio `Evento`, que é mutável — o método `atualizar(...)` fica acessível ao adapter web. Avaliar expor um DTO de saída ou uma view imutável para fechar o encapsulamento do núcleo.
  evidence: Levantado na revisão adversarial do refactor de interfaces. A inversão de dependência hoje é de tipo, não de encapsulamento. Adiado por ser mudança de contrato bem maior que o refactor, afetando controller, testes e possivelmente o formato de resposta.

- source_spec: `_bmad-output/implementation-artifacts/spec-multiplos-eventos.md`
  summary: Sem o 409 e sem `DELETE /api/eventos/{id}`, um POST repetido ou duplo-clique cria eventos duplicados permanentes — a API não oferece nenhuma forma de removê-los. Avaliar endpoint de exclusão e/ou alguma proteção contra duplicata (índice único por nome+data, ou chave de idempotência).
  evidence: Levantado na revisão adversarial. Sob o invariante de evento único isso era impossível por construção; a garantia caiu e nada a substituiu. `DELETE` está marcado como "Ask First" na spec, então fica registrado como decisão pendente em vez de omissão silenciosa.

- source_spec: `_bmad-output/implementation-artifacts/spec-multiplos-eventos.md`
  summary: `GET /api/eventos` carrega e serializa a tabela inteira, sem limite nem paginação.
  evidence: Levantado na revisão adversarial. Era seguro por construção quando só existia um evento. Paginação está marcada como "Ask First" na spec; para uso pessoal com poucos casamentos o risco é baixo, mas a ausência de limite passa a ser uma escolha, não um dado da modelagem.
