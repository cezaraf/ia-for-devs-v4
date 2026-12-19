# Relatório de QA — task_03

## Resumo

- Data: 2026-12-18
- Status: APROVADO
- Motivo (se REPROVADO): n/a
- Cenários verificados: SCN-012..SCN-020 e SCN-051 (10/10 PASSOU)
- Bugs encontrados: BUG-003 e BUG-004 (P3, não bloqueantes)

## Ambiente

- Comandos executados:
  - `cd backend && ./mvnw test` (116 testes, 0 falhas, BUILD SUCCESS)
  - curl local: `/healthcheck`, `/api/cities` (ausente, `a`, ` ab `, Reykjavik), `/api/weather` (91, abc, 90/180, coordenadas válidas), `/api/inexistente`, `POST /api/cities`; `grep` das coordenadas no log do backend
- Dados de teste: Coordenadas -27.6153/-48.6318 e 90/180; nomes Reykjavik, São José, `a`, ` ab `.
- Dependências mockadas: Open-Meteo (`@MockitoBean OpenMeteoClient`) nos testes de controller.

## Cenários verificados

| Comportamento | Cenário | Fluxo | Resultado | Evidência |
| --- | --- | --- | --- | --- |
| Busca de cidades | SCN-012 | 200 com array de `CityResponse` | PASSOU | `WeatherControllerTest`; curl Reykjavik/São José -> 200 JSON conforme contrato |
| Clima atual | SCN-013 | 200 com `WeatherResponse`, inclusive ±90/±180 | PASSOU | `WeatherControllerTest`; curl `latitude=90&longitude=180` -> 200 |
| Validação de parâmetros | SCN-014 | `name` ausente ou `a` -> 400 com detail exato | PASSOU | curl `/api/cities` e `?name=a` -> 400 `application/problem+json`, detail 'O parâmetro 'name' deve ter entre 2 e 100 caracteres.' |
| Busca de cidades | SCN-015 | Nome com espaços é aparado (`%20ab%20`) | PASSOU | `WeatherControllerTest`; curl `%20ab%20` passou a validação e consultou o provedor (resposta 504 transitória do provedor, não 400) |
| Validação de parâmetros | SCN-016 | Latitude 91 e `abc` -> 400 com detail das coordenadas | PASSOU | curl -> 400 `problem+json`, detail exato |
| Falhas do provedor | SCN-017 | 502 nos dois endpoints | PASSOU | `WeatherControllerTest` (502 `problem+json`) |
| Falhas do provedor | SCN-018 | 504 nos dois endpoints | PASSOU | `WeatherControllerTest`; curl observou 504 `problem+json` real em timeout da Geocoding |
| Erros padronizados | SCN-019 | `/api/inexistente` -> 404 `problem+json` | PASSOU | curl -> 404 `application/problem+json` (ver BUG-004 sobre o `detail`); 405 em `POST /api/cities` também `problem+json` |
| Healthcheck | SCN-020 | `GET /healthcheck` -> 200 'OK' | PASSOU | curl -> `OK` 200 `text/plain` |
| Falhas do provedor | SCN-051 | Coordenadas ausentes do log | PASSOU | `WeatherControllerTest` (`OutputCaptureExtension`); `grep` das coordenadas no log do backend local: 0 ocorrências |

## Impactos contratuais

| Domínio | Impacto | Verificação | Resultado |
| --- | --- | --- | --- |
| clima | Validação, API de cidades/clima, erros padronizados, healthcheck | Testes + curl | OK |

## Cobertura backend/frontend

| Camada | Verificação | Resultado | Evidência |
| --- | --- | --- | --- |
| Backend (controller/service/handler) | `WeatherControllerTest` (21) + `WeatherServiceTest` | PASSOU | BUILD SUCCESS |
| API local | curl nas rotas listadas | PASSOU | Formatos e status conferem |

## Segurança e isolamento

| Verificação | Resultado | Observações |
| --- | --- | --- |
| Sem stack trace/corpo do provedor nas respostas | PASSOU | Respostas contêm só `detail` fixo; ver BUG-004 (P3) para o texto do 404 |
| Sem coordenadas no log (RNF-002) | PASSOU | Teste automatizado e grep no log local |
| Parsing numérico estrito | Ressalva | `Double.parseDouble` aceita sufixos (`10d`) e `toCardinal` quebra com negativos — BUG-003 (P3) |

## Acessibilidade / performance

| Verificação | Resultado | Observações |
| --- | --- | --- |
| Tempo de resposta | OK | Chamadas locais em segundos; timeouts de 3s/5s respeitados |

## Bugs

| Bug | Severidade | Status |
| --- | --- | --- |
| BUG-003 | P3 | Aberto |
| BUG-004 | P3 | Aberto |

## Conclusão

API pública, validação e erros padronizados conforme o contrato. Duas ressalvas P3 (BUG-003, BUG-004) não bloqueiam.
