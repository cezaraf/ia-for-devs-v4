---
status: completed
title: "Task 7.0: Falhas no painel e Tentar novamente"
type: frontend
complexity: medium
dependencies:
  - task_05
---

# Task 7.0: Falhas no painel e Tentar novamente

## Feature atendida

- FEAT-004: Falhas e "Tentar novamente"

## Impacto contratual relacionado

- Domínio: clima
- Impacto: `sdd/incrementos/painel-clima/impacto-contratual/clima/contrato.md`
- Tipo de impacto: NOVO

## Camada e integração

- Tipo: `frontend`
- Backend afetado: Não se aplica (consome os erros `ProblemDetail` da task_03)
- Frontend afetado: `WeatherError` (`weather-error.ts/.html`), `WeatherPanel`
  (estado `error`, mapeamento de falhas, `retry`)
- Contrato entre camadas: `ProblemDetail` (`status`, `detail`) de `/api/*`;
  respostas sem `ProblemDetail` (status 0, proxy)

## Arquivo Gherkin relacionado

- `feature/007__task.feature`

## Visão geral

Mostra o motivo da falha com mensagem específica e permite repetir a última
requisição que falhou com um clique.

## Requisitos cobertos

- RF-007
- RNF-005
- Comportamento: Falhas no painel e "Tentar novamente"

## Regras de negócio cobertas

- BR-012: "Tentar novamente" repete a última requisição que falhou, sem retry automático.
- BR-013: Mensagens por falha (502, 504, backend inacessível, 400 → `detail`).

## Cenários BDD cobertos

- SCN-041: Provedor indisponível
- SCN-042: Provedor sem resposta a tempo
- SCN-043: Backend inacessível
- SCN-044: Rejeição inesperada exibe o detail do backend
- SCN-045: Repetição da requisição que falhou

## Dependências

- task_05

## Subtasks

- [x] 7.1 Implementar `WeatherError` (`role="alert"`, ícone `error` e título "Erro" em `text-danger`, borda 1px `border-danger`, botão ghost "Tentar novamente" com `retryRequested`)
- [x] 7.2 Implementar no `WeatherPanel` o mapeamento de falhas guiado por `ProblemDetail` (ADR-003) e o `retry` com os mesmos parâmetros
- [x] 7.3 Garantir que nenhuma falha dispara nova tentativa automática
- [x] 7.4 Citar os `SCN-*` no nome dos testes (`it('SCN-0NN …')`), sem runner BDD (ADR-005)
- [x] 7.5 Implementar em `weather-panel.spec.ts` os testes de 502, 504, status 0, `500 text/plain` vazio, 400 e "Tentar novamente" (busca e clima)
- [x] 7.6 Validar estado de erro, `role="alert"` e consumo dos erros do contrato backend

## Detalhes de implementação

Consultar `techspec.md` (Frontend → `WeatherPanel` mapeamento de falhas,
`WeatherError`) e ADR-003. Vermelho só no ícone, título e borda do erro.

## Critérios de sucesso

- SCN-041 a SCN-045 verdes.
- `cd frontend && npx ng test --watch=false` e `npx ng build` verdes.

## Testes planejados

- TST-041: `weather-panel.spec.ts` — SCN-041, 502 → componente de erro completo.
- TST-042: `weather-panel.spec.ts` — SCN-042, 504 → mensagem de timeout.
- TST-043: `weather-panel.spec.ts` — SCN-043, status 0 e `500 text/plain` vazio → "Não foi possível conectar ao servidor.".
- TST-044: `weather-panel.spec.ts` — SCN-044, 400 → `detail`.
- TST-045: `weather-panel.spec.ts` — SCN-045, mesma URL/params repetidos para busca e clima.

## Fora de escopo

- Falhas de geolocalização (texto secundário, task_08); retry automático.
