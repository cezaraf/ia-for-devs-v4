---
status: completed
title: "Task 2.0: Mapeamento do clima atual"
type: backend
complexity: low
dependencies:
  - task_01
---

# Task 2.0: Mapeamento do clima atual

## Feature atendida

- FEAT-002: Exibição do clima atual

## Impacto contratual relacionado

- Domínio: clima
- Impacto: `sdd/incrementos/painel-clima/impacto-contratual/clima/contrato.md`
- Tipo de impacto: NOVO

## Camada e integração

- Tipo: `backend`
- Backend afetado: `WeatherCondition` (enum WMO), `WeatherResponse` (record),
  `WeatherService` (mapeamento `CurrentConditions` → `WeatherResponse` e
  `toCardinal`)
- Frontend afetado: Não se aplica
- Contrato entre camadas: `WeatherResponse` (formato JSON de `/api/weather`,
  exposto na task_03)

## Arquivo Gherkin relacionado

- `feature/002__task.feature`

## Visão geral

Traduz os valores brutos do provedor para o que o Visitante do painel lê:
descrição pt-BR e ícone por código WMO e dia/noite, e direção do vento em
ponto cardeal.

## Requisitos cobertos

- RF-004
- Comportamento: Clima atual por coordenadas

## Regras de negócio cobertas

- BR-007: Condição derivada do código WMO e de dia/noite; desconhecido → "Condição desconhecida"/`cloud`.
- BR-008: Graus → N, NE, L, SE, S, SO, O, NO por `round(graus / 45) % 8`.
- BR-009: Resposta com os campos do contrato (`observedAt` como string local).

## Cenários BDD cobertos

- SCN-008: Código WMO conhecido
- SCN-009: Código fora da tabela
- SCN-010: Direção do vento em ponto cardeal
- SCN-011: Condições atuais mapeadas para a resposta

## Dependências

- task_01

## Subtasks

- [x] 2.1 Criar `WeatherCondition` com a tabela completa da BR-007 e `fromCode`/`icon(isDay)`
- [x] 2.2 Criar `WeatherResponse` e o mapeamento no `WeatherService` a partir de `CurrentConditions`
- [x] 2.3 Implementar `toCardinal` com a fórmula da spec
- [x] 2.4 Citar os `SCN-*` no nome dos testes (`@DisplayName`), sem runner BDD (ADR-005)
- [x] 2.5 Implementar `WeatherServiceTest` (parametrizado sobre todos os códigos WMO dia/noite, desconhecido, pontos cardeais e mapeamento completo)
- [x] 2.6 Validar o payload `WeatherResponse` consumido pelo frontend (nomes de campo da spec)

## Detalhes de implementação

Consultar `techspec.md` (Backend → `WeatherService`, `WeatherCondition`,
Records) e ADR-002.

## Critérios de sucesso

- Cenários SCN-008 a SCN-011 verdes em `WeatherServiceTest`.
- Regras BR-007, BR-008 e BR-009 aplicadas.
- `cd backend && ./mvnw test` verde.

## Testes planejados

- TST-008: `WeatherServiceTest` — SCN-008, todos os códigos da BR-007 em dia e noite.
- TST-009: `WeatherServiceTest` — SCN-009, código 42 → "Condição desconhecida"/`cloud`.
- TST-010: `WeatherServiceTest` — SCN-010, graus de 0 a 360 incluindo 22.4, 22.5, 337.5 e 360.
- TST-011: `WeatherServiceTest` — SCN-011, mapeamento completo para `WeatherResponse`.

## Fora de escopo

- Validação de parâmetros e endpoints (task_03); exibição no frontend (task_06).
