# Relatório de review — painel-clima

## Resumo

- Status: APROVADO
- Data: 2026-12-18
- Escopo revisado: diff acumulado do incremento (task_01..task_08) após as correções da etapa 09 (REVIEW-001..007, BUG-001..005). Repo sem commits (tudo não rastreado): revisão por leitura integral de `WeatherService`, `WeatherExceptionHandler`, testes afetados e artefatos SDD.

Nenhuma P0/P1/P2/P3 aberta. Cenários `@MANUAL-ONLY` (SCN-024, 025, 026, 039, 040) seguem pendentes para o QA (08).

## Gates executados

| Gate | Comando | Resultado | Observação |
| --- | --- | --- | --- |
| Validação SDD | `sdd validate painel-clima` | PASSOU | "all tasks valid (8 tasks, 8 features)" |
| Backend | `cd backend && ./mvnw test` | PASSOU | 121 testes (contextLoads 1, OpenMeteoClientTest 7, WeatherControllerTest 25, WeatherServiceTest 88), 0 falhas |
| Frontend testes | `cd frontend && npx ng test --watch=false` | PASSOU | 3 arquivos, 45 testes |
| Frontend build | `cd frontend && npx ng build` | PASSOU | prerender de 1 rota concluído |
| Contratos vivos | `sdd/contratos/` | INALTERADO | sem alteração fora do fechamento |

Nada foi executado contra produção ou serviços reais.

## Verificação das correções REVIEW-006 e REVIEW-007

| Issue | Resultado | Evidência |
| --- | --- | --- |
| REVIEW-006 | CONFIRMADA | `WeatherService.parse` exige `t.length() <= 32` antes de `NUMBER.matcher`; entrada maior cai no mesmo 400 `COORDS_ERROR`. Teste `hugeCoordinate` (16000 dígitos + `x`, 400 em < 500 ms) verde. Limite de 32 não rejeita coordenada válida realista. |
| REVIEW-007 | CONFIRMADA | `handleExceptionInternal` troca o `detail` só para 4xx != 400 (404, 405, 406, 415, demais) com texto fixo pt-BR. Testes `notFound` e `methodNotAllowed` verdes; `Allow` e `problem+json` preservados. |

Sem regressão: 400 do service (`ResponseStatusException` 400) mantém o `detail` do contrato (SCN-014/016 verdes); 502/504 seguem pelos `@ExceptionHandler` próprios, fora de `handleExceptionInternal` (SCN-019 verde); 500 genérico inalterado, sem expor mensagem/stack; SCN-020 (healthcheck) verde.

## Cobertura de SCN

Todos os SCN-001..SCN-052 têm teste que cita o ID, exceto os `@MANUAL-ONLY` justificados acima.

## Achados

Nenhum achado novo. Observações sem issue:

- `target/surefire-reports/...TmpProbeTest.txt` é resíduo de build de sonda temporária; não há `TmpProbeTest` no código-fonte (apenas artefato em `target/`, não versionável).
- `execucao.md` ainda tem itens `[ ]` de gates/review, a fechar no fluxo (10).
