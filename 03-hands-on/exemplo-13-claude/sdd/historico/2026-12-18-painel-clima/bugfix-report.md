# Relatório de Bugfix

## Resumo

- Total de bugs tratados: 5 (BUG-001..005) + REVIEW-001..005
- Bugs corrigidos: 5
- Bugs pendentes: 0
- Testes de regressão criados: 4 frontend/backend novos (BUG-001, BUG-002, `invalidWindDirection`) + casos novos em SCN-016 e `notFound`

## Detalhes

| Bug | Severidade | Camada | Status | Causa raiz | Correção | Testes |
| --- | --- | --- | --- | --- | --- | --- |
| BUG-001 | P2 | frontend | Corrigido | `onLocate` cancela clima pendente sem restaurar `view` | `geoFail()` restaura `idle` | weather-panel.spec (BUG-001; falha sem a correção) |
| BUG-002 | P3 | frontend | Corrigido | mensagem fora do `aria-live`; ícones sem uso | mensagem movida; `icon_names` enxuto | weather-panel.spec (BUG-002) |
| BUG-003 | P3 | backend | Corrigido | graus sem validação; `parseDouble` permissivo | 502 p/ direção inválida; regex numérica | WeatherServiceTest, WeatherControllerTest SCN-016 |
| BUG-004 | P3 | backend | Corrigido | 404 usa mensagem da exceção Spring | detail fixo pt-BR | WeatherControllerTest.notFound |
| BUG-005 | P3 | frontend/docs | Corrigido | Prettier; INDEX pending | `prettier --write`; INDEX completed | prettier --check |

## Contratos e impactos

- Impactos contratuais ajustados: nenhum
- Divergências resolvidas: nenhuma

## Validação

- Lint: Prettier ok (não há lint)
- Typecheck/Build: `npx ng build` ok (prerender)
- Testes: backend 119 verdes; frontend 45 verdes
- E2E: n/a

## Riscos restantes

Reexecutar QA da task_08 (08) e review (07); cenários `@MANUAL-ONLY` seguem pendentes.

## Adendo — REVIEW-006 e REVIEW-007 (P3)

| Issue | Correção | Testes |
| --- | --- | --- |
| REVIEW-006 | `parse` limita a entrada a 32 caracteres antes da regex (evita backtracking) | `WeatherControllerTest.hugeCoordinate` |
| REVIEW-007 | `handleExceptionInternal` define detail pt-BR fixo para 4xx de infraestrutura (404, 405, 406, 415, demais); 400 mantém o detail do service | `WeatherControllerTest.methodNotAllowed`, `notFound` |

Validação: `./mvnw test` 121 testes verdes.
