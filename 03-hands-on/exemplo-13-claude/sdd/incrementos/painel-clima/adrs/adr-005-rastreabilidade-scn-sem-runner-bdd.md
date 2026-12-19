# ADR-005 — Rastreabilidade de `SCN` sem runner BDD

- Status: Aceito
- Data: 2026-12-18
- Incremento: painel-clima
- Critério: (a) escolha entre alternativas de processo de teste

## Contexto

O fluxo SDD pede `.feature` com `@SCN-*` ligado a runner BDD estrito "quando o
projeto usar BDD". Este projeto não usa BDD e `constraints.md` proíbe novas
dependências Maven/npm (Cucumber, Playwright). jsdom não calcula layout.

## Decisão

- `.feature` (Gherkin pt-BR) é a especificação dos cenários; cada `SCN-NNN` é
  provado por teste que cita o ID no nome: JUnit `@DisplayName("SCN-0NN …")`,
  Vitest `it('SCN-0NN …', …)`.
- Só cenários que dependem de layout/renderização real do navegador recebem
  `@MANUAL-ONLY` com justificativa e são verificados no QA (08): breakpoints
  375/768px e altura igual skeleton/card; outline de foco visível; contraste e
  movimento reduzido; aba Network. Cenários com dados do provedor (Curitiba,
  Reykjavik, São José, 5xx, timeout) são automatizados com fixtures; a jornada
  real com a Open-Meteo é evidência adicional do QA, não isenção.
- Tasks não devem criar subtarefas de runner BDD/E2E.

## Alternativas consideradas

- Cucumber-JVM / cucumber-js / Playwright: exigem dependências proibidas.

## Consequências

- `grep -rn "SCN-0NN" backend/src/test frontend/src` localiza a prova de cada
  cenário.
- Cenários `@MANUAL-ONLY` exigem evidência manual no QA (08) e na consolidação
  (10).
