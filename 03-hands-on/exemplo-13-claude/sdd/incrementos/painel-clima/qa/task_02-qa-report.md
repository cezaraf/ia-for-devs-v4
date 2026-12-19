# Relatório de QA — task_02

## Resumo

- Data: 2026-12-18
- Status: APROVADO
- Motivo (se REPROVADO): n/a
- Cenários verificados: SCN-008..SCN-011 (4/4 PASSOU)
- Bugs encontrados: BUG-003 (P3, fora dos SCN) afeta `toCardinal`; não reprova a task

## Ambiente

- Comandos executados:
  - `cd backend && ./mvnw test` (116 testes, 0 falhas, BUILD SUCCESS)
  - curl `/api/weather?latitude=90&longitude=180` e `latitude=-27.6153&longitude=-48.6318`
- Dados de teste: Todos os códigos WMO (dia/noite), 42 (desconhecido), graus 0..360 (22.4, 22.5, 337.5, 360).
- Dependências mockadas: Open-Meteo nos testes automatizados.

## Cenários verificados

| Comportamento | Cenário | Fluxo | Resultado | Evidência |
| --- | --- | --- | --- | --- |
| Clima atual por coordenadas | SCN-008 | Todos os códigos da BR-007, dia e noite | PASSOU | `WeatherServiceTest` (SCN-008, parametrizado) |
| Clima atual por coordenadas | SCN-009 | Código desconhecido -> 'Condição desconhecida'/`cloud` | PASSOU | `WeatherServiceTest` (SCN-009) |
| Clima atual por coordenadas | SCN-010 | 337,5° e 360° -> N; fronteiras 22.4/22.5 | PASSOU | `WeatherServiceTest` (SCN-010) |
| Clima atual por coordenadas | SCN-011 | Mapeamento completo para `WeatherResponse` | PASSOU | `WeatherServiceTest` (SCN-011); curl: código 53 -> 'Garoa moderada'/`rainy`, vento NE; código 3 -> 'Nublado'/`cloud`, NO |

## Impactos contratuais

| Domínio | Impacto | Verificação | Resultado |
| --- | --- | --- | --- |
| clima | Clima atual por coordenadas (WMO, cardinal) | Testes + curl | OK |

## Cobertura backend/frontend

| Camada | Verificação | Resultado | Evidência |
| --- | --- | --- | --- |
| Backend (service/enum) | `WeatherServiceTest` | PASSOU | 87 testes |

## Segurança e isolamento

| Verificação | Resultado | Observações |
| --- | --- | --- |
| Dados inválidos do provedor | Ressalva | `toCardinal` com graus negativos lança `ArrayIndexOutOfBoundsException` (500 em vez de 502) — BUG-003 (P3); fora do contrato testado |

## Acessibilidade / performance

| Verificação | Resultado | Observações |
| --- | --- | --- |
| n/a | n/a |  |

## Bugs

| Bug | Severidade | Status |
| --- | --- | --- |
| BUG-003 | P3 | Aberto |

## Conclusão

Mapeamento WMO e ponto cardeal conferem com BR-007 e com a spec. A ressalva de graus negativos é P3 e está em BUG-003.
