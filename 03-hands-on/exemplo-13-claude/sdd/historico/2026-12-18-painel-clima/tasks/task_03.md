---
status: completed
title: "Task 3.0: API pública de clima e erros padronizados"
type: backend
complexity: medium
dependencies:
  - task_01
  - task_02
---

# Task 3.0: API pública de clima e erros padronizados

## Feature atendida

- FEAT-001: Busca e escolha de cidade
- FEAT-002: Exibição do clima atual
- FEAT-004: Falhas e "Tentar novamente"

## Impacto contratual relacionado

- Domínio: clima
- Impacto: `sdd/incrementos/painel-clima/impacto-contratual/clima/contrato.md`
- Tipo de impacto: NOVO

## Camada e integração

- Tipo: `backend`
- Backend afetado: `WeatherController` (`GET /api/cities`, `GET /api/weather`),
  validação no `WeatherService`, `WeatherExceptionHandler` (global);
  `HealthCheckController` intocado
- Frontend afetado: Não se aplica
- Contrato entre camadas: `GET /api/cities` → `CityResponse[]`;
  `GET /api/weather` → `WeatherResponse`; erros `application/problem+json`
  (ADR-001)

## Arquivo Gherkin relacionado

- `feature/003__task.feature`

## Visão geral

Expõe o contrato público consumido pelo painel, com validação manual (todo 400
com o `detail` exato) e conversão de toda falha em `ProblemDetail`.

## Requisitos cobertos

- RF-001, RF-002, RF-004, RF-007
- RNF-002, RNF-003, RNF-010
- Comportamento: Busca de cidades habitadas
- Comportamento: Validação de parâmetros da API de clima
- Comportamento: Clima atual por coordenadas
- Comportamento: Falhas do provedor e erros padronizados

## Regras de negócio cobertas

- BR-002: Nome com 2 a 100 caracteres após trim; 400 com detail exato.
- BR-005: Busca devolve de 0 a 5 cidades no formato do contrato.
- BR-006: Latitude [-90, 90] e longitude [-180, 180] numéricas; 400 com detail exato.
- BR-014: Indisponível → 502 "Serviço de clima indisponível."; sem resposta a tempo → 504 "O serviço de clima não respondeu a tempo.".

## Cenários BDD cobertos

- SCN-012: Busca de cidades pela API
- SCN-013: Clima atual pela API
- SCN-014: Nome inválido é rejeitado
- SCN-015: Nome com espaços nas extremidades é aparado
- SCN-016: Coordenadas inválidas são rejeitadas
- SCN-017: Provedor indisponível
- SCN-018: Provedor sem resposta a tempo
- SCN-019: Rota inexistente
- SCN-020: Healthcheck continua respondendo
- SCN-051: Coordenadas ausentes do log da aplicação

## Dependências

- task_01
- task_02

## Subtasks

- [x] 3.1 Criar `WeatherController` com parâmetros `String` `required = false` (ADR-001)
- [x] 3.2 Garantir que os nomes de campo JSON de `CityResponse`/`WeatherResponse` batem com `prompt_3.md`
- [x] 3.3 Implementar a validação no `WeatherService` (`ResponseStatusException` 400) e o `WeatherExceptionHandler` (502, 504, catch-all 500, base para 404/405)
- [x] 3.4 Citar os `SCN-*` no nome dos testes (`@DisplayName`), sem runner BDD (ADR-005)
- [x] 3.5 Estender `WeatherServiceTest` com os casos de validação de `name`, `latitude` e `longitude`
- [x] 3.6 Implementar `WeatherControllerTest` (`@WebMvcTest` com todos os controllers, `@Import(WeatherService.class)`, `@MockitoBean OpenMeteoClient`)
- [x] 3.7 Verificar com `OutputCaptureExtension` que as coordenadas enviadas não aparecem no log nas respostas 200/502/504 (SCN-051, RNF-002)
- [x] 3.8 Validar endpoints, `application/problem+json`, `detail` exato, `instance` e `GET /healthcheck` → "OK"

## Detalhes de implementação

Consultar `techspec.md` (Backend → `WeatherController`, `WeatherService`,
`WeatherExceptionHandler`; Contrato entre camadas) e ADR-001.

## Critérios de sucesso

- Cenários SCN-012 a SCN-020 e SCN-051 verdes.
- Nenhuma coordenada do visitante no log (SCN-051, TST-051).
- Nenhuma resposta de erro expõe stack trace, mensagem de exceção ou corpo do provedor.
- `cd backend && ./mvnw test` verde; `GET /healthcheck` → "OK".

## Testes planejados

- TST-012: `WeatherControllerTest` — SCN-012, 200 com array de `CityResponse`.
- TST-013: `WeatherControllerTest` — SCN-013, 200 com `WeatherResponse` (incluindo limites ±90/±180).
- TST-014: `WeatherControllerTest` + `WeatherServiceTest` — SCN-014, nome inválido → 400.
- TST-015: `WeatherControllerTest` — SCN-015, nome aparado antes da consulta.
- TST-016: `WeatherControllerTest` + `WeatherServiceTest` — SCN-016, coordenadas inválidas → 400.
- TST-017: `WeatherControllerTest` — SCN-017, 502 nos dois endpoints.
- TST-018: `WeatherControllerTest` — SCN-018, 504 nos dois endpoints.
- TST-019: `WeatherControllerTest` — SCN-019, 404 `ProblemDetail`.
- TST-020: `WeatherControllerTest` — SCN-020, `/healthcheck` → "OK".
- TST-051: `WeatherControllerTest` — SCN-051 (RNF-002), `OutputCaptureExtension` nas respostas 200/502/504 de `/api/weather` sem as coordenadas enviadas no log.

## Fora de escopo

- CORS, autenticação, cache, rate limit e versionamento de URL.
- Frontend (tasks 04–08).
