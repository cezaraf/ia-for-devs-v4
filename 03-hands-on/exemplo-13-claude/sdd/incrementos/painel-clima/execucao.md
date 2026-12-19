# Tasks: painel-clima

## Rastreabilidade canônica

| Item | Domínio | Comportamento | SCN | Task | Teste planejado |
| --- | --- | --- | --- | --- | --- |
| RF-001, RNF-004, BR-003, BR-016 | clima | Busca de cidades habitadas | SCN-001..SCN-004 | [task_01](tasks/task_01.md) | TST-001..TST-004 |
| RF-004, BR-009 | clima | Clima atual por coordenadas | SCN-005 | [task_01](tasks/task_01.md) | TST-005 |
| RF-007, RNF-003, RNF-004, BR-014 | clima | Falhas do provedor e erros padronizados | SCN-006, SCN-007 | [task_01](tasks/task_01.md) | TST-006, TST-007 |
| RF-004, BR-007, BR-008, BR-009 | clima | Clima atual por coordenadas | SCN-008..SCN-011 | [task_02](tasks/task_02.md) | TST-008..TST-011 |
| RF-001, BR-005 | clima | Busca de cidades habitadas | SCN-012, SCN-015 | [task_03](tasks/task_03.md) | TST-012, TST-015 |
| RF-004, BR-006 | clima | Clima atual por coordenadas | SCN-013 | [task_03](tasks/task_03.md) | TST-013 |
| RF-002, BR-002, BR-006 | clima | Validação de parâmetros da API de clima | SCN-014, SCN-016 (aceite: SCN-013, SCN-015) | [task_03](tasks/task_03.md) | TST-014, TST-016 (aceite: TST-013, TST-015) |
| RF-007, RNF-003, RNF-010, BR-014 | clima | Falhas do provedor e erros padronizados | SCN-017..SCN-020 | [task_03](tasks/task_03.md) | TST-017..TST-020 |
| RNF-002 | clima | Falhas do provedor e erros padronizados (sem coordenadas em log) | SCN-051 | [task_03](tasks/task_03.md) | TST-051 |
| RNF-001, RNF-005, RNF-007, RNF-008, RNF-009 | clima | Painel inicial e cliente da API | SCN-021..SCN-026 | [task_04](tasks/task_04.md) | TST-021..TST-026 |
| RF-001..RF-003, RF-006, RNF-005, BR-001, BR-004, BR-005, BR-011 | clima | Busca e escolha de cidade no painel | SCN-027..SCN-035, SCN-052 | [task_05](tasks/task_05.md) | TST-027..TST-035, TST-052 |
| RF-004, RF-006, RNF-005, RNF-006, RNF-007, BR-009, BR-010, BR-017 | clima | Exibição do clima atual no painel | SCN-036..SCN-040 | [task_06](tasks/task_06.md) | TST-036..TST-040 |
| RF-007, RNF-005, BR-012, BR-013 | clima | Falhas no painel e "Tentar novamente" | SCN-041..SCN-045 | [task_07](tasks/task_07.md) | TST-041..TST-045 |
| RF-005, RNF-002, RNF-009, BR-010, BR-011, BR-015 | clima | Clima da localização atual | SCN-046..SCN-050 | [task_08](tasks/task_08.md) | TST-046..TST-050 |

## Checklist

- [x] [`task_01`](tasks/task_01.md) — Integração do backend com a Open-Meteo
- [x] [`task_02`](tasks/task_02.md) — Mapeamento do clima atual
- [x] [`task_03`](tasks/task_03.md) — API pública de clima e erros padronizados
- [x] [`task_04`](tasks/task_04.md) — Shell do painel, design system e cliente da API
- [x] [`task_05`](tasks/task_05.md) — Busca e escolha de cidade no painel
- [x] [`task_06`](tasks/task_06.md) — Exibição do clima atual no painel
- [x] [`task_07`](tasks/task_07.md) — Falhas no painel e Tentar novamente
- [x] [`task_08`](tasks/task_08.md) — Clima da localização atual

## Gates

- [ ] `sdd validate painel-clima`
- [ ] `cd backend && ./mvnw test`; `cd frontend && npx ng test --watch=false` e `npx ng build` (com prerender); `GET /healthcheck` → "OK" (sem lint/E2E no projeto)
- [x] review
- [x] QA (inclui `@MANUAL-ONLY`: SCN-024, SCN-025, SCN-026, SCN-039, SCN-040)
- [ ] fechamento
