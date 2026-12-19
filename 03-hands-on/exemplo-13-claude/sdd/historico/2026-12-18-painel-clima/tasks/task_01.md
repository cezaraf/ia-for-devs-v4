---
status: completed
title: "Task 1.0: Integração do backend com a Open-Meteo"
type: backend
complexity: medium
dependencies: []
---

# Task 1.0: Integração do backend com a Open-Meteo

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
- Backend afetado: `application.properties` (URLs base e `spring.http.clients.*`);
  pacote `com.cezar.dev.airquality.weather`: `OpenMeteoClient` (com
  `CurrentConditions` e records JSON privados), `CityResponse`,
  `UpstreamUnavailableException`, `UpstreamTimeoutException`
- Frontend afetado: Não se aplica
- Contrato entre camadas: `CityResponse` (formato JSON de `/api/cities`,
  exposto na task_03)

## Arquivo Gherkin relacionado

- `feature/001__task.feature`

## Visão geral

Cria a única classe que conhece URLs e JSON da Open-Meteo: busca cidades
(filtrando locais habitados e limitando a 5) e condições atuais, traduzindo
toda falha do provedor em "indisponível" ou "sem resposta a tempo". Base de
todos os endpoints do domínio.

## Requisitos cobertos

- RF-001, RF-004, RF-007
- RNF-002, RNF-003, RNF-004
- Comportamento: Busca de cidades habitadas
- Comportamento: Clima atual por coordenadas
- Comportamento: Falhas do provedor e erros padronizados

## Regras de negócio cobertas

- BR-003: Só locais habitados (`PPL*`), 5 primeiros na ordem do provedor.
- BR-009: Unidades padrão e `timezone=auto`.
- BR-014: Falhas do provedor → indisponível (4xx/5xx, conexão, JSON inválido/incompleto) ou sem resposta a tempo (timeouts 3s/5s).
- BR-016: Termo repassado sem interpretação do qualificador.

## Cenários BDD cobertos

- SCN-001: Aeroporto é descartado e sobra uma cidade
- SCN-002: Mais de 5 locais habitados são limitados aos 5 primeiros
- SCN-003: Resposta sem local habitado vira lista vazia
- SCN-004: Parâmetros da consulta de cidades
- SCN-005: Consulta das condições atuais
- SCN-006: Falha do provedor é classificada como indisponível
- SCN-007: Tempo esgotado é classificado como sem resposta a tempo

## Dependências

- Nenhuma

## Subtasks

- [x] 1.1 Adicionar ao `application.properties` as URLs base `openmeteo.*` e os timeouts `spring.http.clients.connect-timeout=3s`/`read-timeout=5s`
- [x] 1.2 Criar `CityResponse`, as exceções upstream e o `OpenMeteoClient` com um único `RestClient` e URL base por chamada (ADR-002)
- [x] 1.3 Aplicar filtro `PPL*`, limite 5, detecção de dados incompletos e tradução de falhas (cadeia de causas da `ResourceAccessException`)
- [x] 1.4 Citar os `SCN-*` no nome dos testes (`@DisplayName`), sem runner BDD (ADR-005)
- [x] 1.5 Implementar `OpenMeteoClientTest` com `@RestClientTest` + `MockRestServiceServer` (sem chamar a API real)
- [x] 1.6 Validar que `AirqualityApplicationTests.contextLoads` continua verde com as novas propriedades
- [x] 1.7 Validar os payloads de `CityResponse` e `CurrentConditions` consumidos pelas tasks 02 e 03

## Detalhes de implementação

Consultar `techspec.md` (Backend → `OpenMeteoClient`) e ADR-002. Valores do
visitante só como variáveis de URI; coordenadas com
`BigDecimal.valueOf(v).toPlainString()`; records externos com `@JsonProperty`
e `@JsonIgnoreProperties(ignoreUnknown = true)`; exceções sem texto do
provedor; nenhum log com coordenadas.

## Critérios de sucesso

- Cenários SCN-001 a SCN-007 verdes em `OpenMeteoClientTest`.
- Regras BR-003, BR-009, BR-014 e BR-016 aplicadas.
- Nenhum teste chama a Open-Meteo real; nenhuma coordenada em log.
- `cd backend && ./mvnw test` verde.

## Testes planejados

- TST-001: `OpenMeteoClientTest` — SCN-001, payload Reykjavik com `PPLC` + `AIRP`.
- TST-002: `OpenMeteoClientTest` — SCN-002, 7 `PPL` + 2 `AIRP` → 5 na ordem.
- TST-003: `OpenMeteoClientTest` — SCN-003, sem `results` e só `AIRP` → `[]`.
- TST-004: `OpenMeteoClientTest` — SCN-004, query `name`/`count`/`language`/`format`.
- TST-005: `OpenMeteoClientTest` — SCN-005, query `current`/`timezone=auto` e parse.
- TST-006: `OpenMeteoClientTest` — SCN-006, 500, 429, JSON inválido, `ConnectException`, sem `current`, `PPL` incompleto.
- TST-007: `OpenMeteoClientTest` — SCN-007, `SocketTimeoutException` e `HttpTimeoutException`.

## Fora de escopo

- Mapeamento WMO e ponto cardeal (task_02); endpoints, validação e
  `ProblemDetail` (task_03); frontend (tasks 04–08).
- Cache, retry, outro provedor, geocodificação reversa.
