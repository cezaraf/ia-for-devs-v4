# Relatório de QA — task_01

## Resumo

- Data: 2026-12-18
- Status: APROVADO
- Motivo (se REPROVADO): n/a
- Cenários verificados: SCN-001..SCN-007 (7/7 PASSOU)
- Bugs encontrados: nenhum

## Ambiente

- Comandos executados:
  - `cd backend && ./mvnw test` (116 testes, 0 falhas, BUILD SUCCESS)
  - `curl localhost:8080/api/cities?name=Reykjavik|São José|Xyzwq|%20ab%20`, `/api/weather?latitude=-27.6153&longitude=-48.6318` (Open-Meteo pública, sem dado pessoal)
- Dados de teste: Payloads JSON fixos em `OpenMeteoClientTest`; Reykjavik, São José, Xyzwq na API local.
- Dependências mockadas: Open-Meteo (`MockRestServiceServer`) nos testes automatizados.

## Cenários verificados

| Comportamento | Cenário | Fluxo | Resultado | Evidência |
| --- | --- | --- | --- | --- |
| Busca de cidades habitadas | SCN-001 | Geocoding com PPLC+AIRP -> 1 cidade | PASSOU | `OpenMeteoClientTest` (SCN-001); curl Reykjavik -> 1 cidade 'Reiquiavique', 200 |
| Busca de cidades habitadas | SCN-002 | 7 PPL -> 5 na ordem do provedor | PASSOU | `OpenMeteoClientTest` (SCN-002); curl São José retornou lista limitada |
| Busca de cidades habitadas | SCN-003 | Sem `results` ou só AIRP -> `[]` | PASSOU | `OpenMeteoClientTest` (SCN-003); curl Xyzwq -> `[]` 200 |
| Busca de cidades habitadas | SCN-004 | Parâmetros name/count=10/language=pt/format | PASSOU | `OpenMeteoClientTest` (SCN-004) |
| Clima atual por coordenadas | SCN-005 | Consulta `current` com `timezone=auto` e parse | PASSOU | `OpenMeteoClientTest` (SCN-005); curl `/api/weather` -> 200 com campos do contrato |
| Falhas do provedor | SCN-006 | 500/429/JSON inválido/conexão recusada/incompleto -> `UpstreamUnavailableException` (502) | PASSOU | `OpenMeteoClientTest` (SCN-006) |
| Falhas do provedor | SCN-007 | `SocketTimeoutException` e `HttpTimeoutException` -> 504 | PASSOU | `OpenMeteoClientTest` (SCN-007); a API local devolveu 504 `problem+json` em timeouts reais intermitentes da Geocoding |

## Impactos contratuais

| Domínio | Impacto | Verificação | Resultado |
| --- | --- | --- | --- |
| clima | Busca de cidades habitadas / falhas do provedor | Testes + curl | OK |

## Cobertura backend/frontend

| Camada | Verificação | Resultado | Evidência |
| --- | --- | --- | --- |
| Backend (client) | `OpenMeteoClientTest` com `MockRestServiceServer` | PASSOU | BUILD SUCCESS, 116 testes |
| Backend (API real local) | curl nas rotas `/api/cities` e `/api/weather` | PASSOU | Formato JSON conforme contrato |

## Segurança e isolamento

| Verificação | Resultado | Observações |
| --- | --- | --- |
| Sem credenciais/URLs externas no frontend | PASSOU | Open-Meteo só no backend |
| Timeouts 3s/5s configurados | PASSOU | `application.properties` |

## Acessibilidade / performance

| Verificação | Resultado | Observações |
| --- | --- | --- |
| n/a (task de backend) | n/a |  |

## Bugs

| Bug | Severidade | Status |
| --- | --- | --- |
| nenhum | - | - |

## Conclusão

Task de integração aprovada: todos os SCN têm teste verde e o comportamento foi confirmado por curl contra o backend local. Observação: a Geocoding pública oscilou entre 200 e 504 durante a verificação (instabilidade externa tratada corretamente como 504).
