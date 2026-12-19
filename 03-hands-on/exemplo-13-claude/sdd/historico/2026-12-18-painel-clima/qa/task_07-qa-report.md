# Relatório de QA — task_07

## Resumo

- Data: 2026-12-18
- Status: APROVADO
- Motivo (se REPROVADO): n/a
- Cenários verificados: SCN-041..SCN-045 (5/5 PASSOU)
- Bugs encontrados: nenhum

## Ambiente

- Comandos executados:
  - `cd frontend && npx ng test --watch=false` (3 arquivos, 43 testes verdes) e `npx ng build` (prerender de 1 rota concluído)
  - curl local confirmando o formato `ProblemDetail` (`status`, `detail`) consumido pelo frontend
- Dados de teste: Respostas 502/504/400 `ProblemDetail`, status 0 e `500 text/plain` vazio.
- Dependências mockadas: HTTP (`HttpTestingController`).

## Cenários verificados

| Comportamento | Cenário | Fluxo | Resultado | Evidência |
| --- | --- | --- | --- | --- |
| Falhas no painel | SCN-041 | 502 -> componente de erro com mensagem de indisponibilidade | PASSOU | `weather-panel.spec.ts` |
| Falhas no painel | SCN-042 | 504 -> mensagem de timeout | PASSOU | `weather-panel.spec.ts` |
| Falhas no painel | SCN-043 | Status 0 e `500 text/plain` -> 'Não foi possível conectar ao servidor.' | PASSOU | `weather-panel.spec.ts` |
| Falhas no painel | SCN-044 | 400 -> `detail` do backend | PASSOU | `weather-panel.spec.ts`; detail real obtido por curl é o texto exibido |
| Falhas no painel | SCN-045 | 'Tentar novamente' repete busca e clima com os mesmos parâmetros | PASSOU | `weather-panel.spec.ts` |

## Impactos contratuais

| Domínio | Impacto | Verificação | Resultado |
| --- | --- | --- | --- |
| clima | Falhas no painel e 'Tentar novamente' | Testes + contrato `ProblemDetail` real | OK |

## Cobertura backend/frontend

| Camada | Verificação | Resultado | Evidência |
| --- | --- | --- | --- |
| Frontend (erro/retry) | `weather-panel.spec.ts` | PASSOU | Sem retry automático |
| Contrato frontend/backend | `ProblemDetail` real (`application/problem+json` com `status`/`detail`) | PASSOU | Confere com ADR-003 |

## Segurança e isolamento

| Verificação | Resultado | Observações |
| --- | --- | --- |
| Mensagens de erro não expõem detalhes internos | PASSOU | Textos fixos em pt-BR |

## Acessibilidade / performance

| Verificação | Resultado | Observações |
| --- | --- | --- |
| `role=alert`, título 'Erro', botão com texto | PASSOU | Verificado nos testes |

## Bugs

| Bug | Severidade | Status |
| --- | --- | --- |
| nenhum | - | - |

## Conclusão

Mapeamento de falhas e retry conforme ADR-003 e contrato.
