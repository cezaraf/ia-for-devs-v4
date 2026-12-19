# Tasks — painel-clima

## Incremento SDD canônico

- Incremento: `sdd/incrementos/painel-clima/incremento.yaml` (rigor `large`)
- Brief: `sdd/incrementos/painel-clima/brief.md`
- PRD: `sdd/incrementos/painel-clima/prd.md`
- TechSpec: `sdd/incrementos/painel-clima/techspec.md`
- ADRs: `sdd/incrementos/painel-clima/adrs/` (ADR-001 a ADR-005)
- Impacto contratual: `sdd/incrementos/painel-clima/impacto-contratual/clima/contrato.md`
- Execução: `sdd/incrementos/painel-clima/execucao.md`
- Gherkin: `sdd/incrementos/painel-clima/tasks/feature/`

## Comandos

```bash
sdd validate painel-clima
sdd status painel-clima
sdd run painel-clima
```

Gates do projeto: `cd backend && ./mvnw test`; `cd frontend && npx ng test --watch=false`
e `npx ng build` (com prerender); `GET /healthcheck` → "OK". O projeto não tem
script de lint nem runner BDD/E2E (ADR-005): cada `SCN-*` é citado no nome do
teste (`@DisplayName` / `it`).

## Tasks

| Task | Status | Tipo | Complexidade | Dependências | Título |
| --- | --- | --- | --- | --- | --- |
| [task_01](task_01.md) | completed | backend | medium | — | Integração do backend com a Open-Meteo |
| [task_02](task_02.md) | completed | backend | low | task_01 | Mapeamento do clima atual |
| [task_03](task_03.md) | completed | backend | medium | task_01, task_02 | API pública de clima e erros padronizados |
| [task_04](task_04.md) | completed | frontend | medium | — | Shell do painel, design system e cliente da API |
| [task_05](task_05.md) | completed | frontend | high | task_03, task_04 | Busca e escolha de cidade no painel |
| [task_06](task_06.md) | completed | frontend | medium | task_05 | Exibição do clima atual no painel |
| [task_07](task_07.md) | completed | frontend | medium | task_05 | Falhas no painel e Tentar novamente |
| [task_08](task_08.md) | completed | frontend | medium | task_06 | Clima da localização atual |

## Impactos contratuais

| Domínio | Tipo | Arquivo | Tipo de incremento |
| --- | --- | --- | --- |
| clima | NOVO (contrato inicial) | `impacto-contratual/clima/contrato.md` | feature full-stack, rigor `large` |

## Cobertura por camada

- **Backend:** task_01 (client Open-Meteo), task_02 (mapeamentos), task_03
  (endpoints, validação, `ProblemDetail`).
- **Frontend:** task_04 (shell, tokens, `WeatherApi`), task_05 (busca/escolha),
  task_06 (cartão/placeholder), task_07 (erros/retry), task_08 (localização).
- **Contratos entre camadas:** `CityResponse`↔`City` e `WeatherResponse`↔`Weather`
  definidos na TechSpec e no ADR-001; produzidos em task_01–task_03 e consumidos
  a partir da task_04 (`WeatherApi`). task_05 depende de task_03 para que o
  painel rode ponta a ponta com o backend real; os erros `ProblemDetail`
  (task_03) alimentam o mapeamento da task_07 (ADR-003).
- Entregas indivisíveis: nenhuma.

## FEATs

| FEAT | Nome | RF |
| --- | --- | --- |
| FEAT-001 | Busca e escolha de cidade | RF-001, RF-002, RF-003 |
| FEAT-002 | Exibição do clima atual | RF-004, RF-006 |
| FEAT-003 | Clima da localização atual | RF-005 |
| FEAT-004 | Falhas e "Tentar novamente" | RF-007 |
| FEAT-005 | Shell, identidade visual e acessibilidade | RNF-001, RNF-005..RNF-010 |

## Matriz de rastreabilidade

| RF/RNF | BR | FEAT | Comportamento | SCN | Task | Testes |
| --- | --- | --- | --- | --- | --- | --- |
| RF-001, RNF-004 | BR-003, BR-016 | FEAT-001 | Busca de cidades habitadas | SCN-001..SCN-004 | task_01 | TST-001..TST-004 (`OpenMeteoClientTest`) |
| RF-004 | BR-009 | FEAT-002 | Clima atual por coordenadas | SCN-005 | task_01 | TST-005 (`OpenMeteoClientTest`) |
| RF-007, RNF-003, RNF-004 | BR-014 | FEAT-004 | Falhas do provedor e erros padronizados | SCN-006, SCN-007 | task_01 | TST-006, TST-007 (`OpenMeteoClientTest`) |
| RF-004 | BR-007, BR-008, BR-009 | FEAT-002 | Clima atual por coordenadas | SCN-008..SCN-011 | task_02 | TST-008..TST-011 (`WeatherServiceTest`) |
| RF-001, RF-003 | BR-005 | FEAT-001 | Busca de cidades habitadas | SCN-012, SCN-015 | task_03 | TST-012, TST-015 (`WeatherControllerTest`) |
| RF-004 | BR-006, BR-009 | FEAT-002 | Clima atual por coordenadas | SCN-013 | task_03 | TST-013 (`WeatherControllerTest`) |
| RF-002 | BR-002, BR-006 | FEAT-001 | Validação de parâmetros da API de clima | SCN-014, SCN-016 (rejeição); SCN-013, SCN-015 (aceite nos limites/aparado) | task_03 | TST-014, TST-016 (`WeatherControllerTest`, `WeatherServiceTest`); TST-013, TST-015 |
| RF-007, RNF-003, RNF-010 | BR-014 | FEAT-004 | Falhas do provedor e erros padronizados | SCN-017..SCN-020 | task_03 | TST-017..TST-020 (`WeatherControllerTest`) |
| RNF-002 | — | FEAT-002 | Falhas do provedor e erros padronizados (sem coordenadas em log) | SCN-051 | task_03 | TST-051 (`WeatherControllerTest`, `OutputCaptureExtension`) |
| RNF-001, RNF-005, RNF-007, RNF-008, RNF-009 | — | FEAT-005 | Painel inicial e cliente da API | SCN-021..SCN-026 | task_04 | TST-021..TST-023 (`app.spec.ts`, `weather-panel.spec.ts`, `weather-api.spec.ts`); TST-024..TST-026 (QA manual) |
| RF-001, RF-002, RF-003, RF-006, RNF-005 | BR-001, BR-004, BR-005, BR-011 | FEAT-001 | Busca e escolha de cidade no painel | SCN-027..SCN-035, SCN-052 | task_05 | TST-027..TST-035, TST-052 (`weather-panel.spec.ts`) |
| RF-004, RF-006, RNF-005, RNF-006, RNF-007 | BR-009, BR-010, BR-017 | FEAT-002 | Exibição do clima atual no painel | SCN-036..SCN-040 | task_06 | TST-036..TST-038 (`weather-panel.spec.ts`); TST-039, TST-040 (QA manual) |
| RF-007, RNF-005 | BR-012, BR-013 | FEAT-004 | Falhas no painel e "Tentar novamente" | SCN-041..SCN-045 | task_07 | TST-041..TST-045 (`weather-panel.spec.ts`) |
| RF-005, RNF-002, RNF-009 | BR-010, BR-011, BR-015 | FEAT-003 | Clima da localização atual | SCN-046..SCN-050 | task_08 | TST-046..TST-050 (`weather-panel.spec.ts`) |

`@MANUAL-ONLY` (verificação obrigatória no QA 08): SCN-024, SCN-025, SCN-026,
SCN-039, SCN-040 — justificativas nas tasks 04 e 06 e no ADR-005.
