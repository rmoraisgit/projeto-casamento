# Trabalho Adiado

- source_spec: none
  summary: Módulo Lista de Convidados — convidados vinculados ao evento, Grupo Familiar opcional com filtro, RSVP de 3 estados (pendente/confirmado/recusado), remoção e indicador de uso do limite.
  evidence: Separado da intenção inicial no multi-goal check do bmad-build. Depende da entidade Evento e do campo limiteMaximoConvidados entregues na primeira spec; juntos excederiam a faixa de 900–1600 tokens do SCOPE STANDARD.

- source_spec: `_bmad-output/implementation-artifacts/spec-modulo-evento-casamento.md`
  summary: Frontend Next.js do Módulo Evento — scaffold do app, client tipado da API REST, página inicial exibindo o evento ou o formulário de criação, edição e exibição dos erros de validação retornados pela API.
  evidence: Spec original ficou em ~2.000 tokens, acima do teto de 1.600 do SCOPE STANDARD. O frontend depende apenas do contrato REST já congelado na I/O Matrix da spec de backend, então a divisão não gera acoplamento pendente.
