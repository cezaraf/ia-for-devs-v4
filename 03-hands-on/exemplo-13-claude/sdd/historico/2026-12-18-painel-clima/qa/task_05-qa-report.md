# Relatório de QA — task_05

## Resumo

- Data: 2026-12-18
- Status: APROVADO
- Motivo (se REPROVADO): n/a
- Cenários verificados: SCN-027..SCN-035 e SCN-052 (10/10 PASSOU)
- Bugs encontrados: nenhum (BUG-001 afeta task_08)

## Ambiente

- Comandos executados:
  - `cd frontend && npx ng test --watch=false` (3 arquivos, 43 testes verdes) e `npx ng build` (prerender de 1 rota concluído)
- Dados de teste: Cidades 'São José' (Santa Catarina, 2 homônimos), 'Reykjavik', 'Xyzwq'.
- Dependências mockadas: HTTP (`HttpTestingController`).

## Cenários verificados

| Comportamento | Cenário | Fluxo | Resultado | Evidência |
| --- | --- | --- | --- | --- |
| Busca e escolha | SCN-027 | Termo inválido sem requisição, `aria-invalid`/`aria-describedby` | PASSOU | `weather-panel.spec.ts` |
| Busca e escolha | SCN-028 | Enter envia o termo aparado | PASSOU | `weather-panel.spec.ts` |
| Busca e escolha | SCN-029 | 1 cidade -> `/api/weather` direto | PASSOU | `weather-panel.spec.ts` |
| Busca e escolha | SCN-030 | Homônimos -> lista, sem clima | PASSOU | `weather-panel.spec.ts` |
| Busca e escolha | SCN-031 | Escolha carrega o clima da opção (-28.21344, -49.16383) | PASSOU | `weather-panel.spec.ts` |
| Busca e escolha | SCN-032 | `[]` -> mensagem + dica sem `role=alert` | PASSOU | `weather-panel.spec.ts` |
| Busca e escolha | SCN-033 | Linha 2 do candidato (nulos omitidos) | PASSOU | `weather-panel.spec.ts` |
| Busca e escolha | SCN-034 | 'Buscar' desabilitado com `aria-busy`, conteúdo mantido | PASSOU | `weather-panel.spec.ts` |
| Busca e escolha | SCN-035 | Busca mais recente vence; anterior cancelada | PASSOU | `weather-panel.spec.ts` |
| Busca e escolha | SCN-052 | Escolha durante busca pendente cancela e reabilita 'Buscar' | PASSOU | `weather-panel.spec.ts` |

## Impactos contratuais

| Domínio | Impacto | Verificação | Resultado |
| --- | --- | --- | --- |
| clima | Busca e escolha de cidade no painel | Testes de componente + revisão do estado de concorrência | OK |

## Cobertura backend/frontend

| Camada | Verificação | Resultado | Evidência |
| --- | --- | --- | --- |
| Frontend (container + apresentacionais) | `weather-panel.spec.ts` | PASSOU | 43 testes no total |
| Contrato frontend/backend | `/api/cities` com `name` aparado; formato `City` igual ao JSON real obtido por curl | PASSOU | Campos idênticos |

## Segurança e isolamento

| Verificação | Resultado | Observações |
| --- | --- | --- |
| Resposta antiga não sobrescreve a nova (`seq` + unsubscribe) | PASSOU | SCN-035 e SCN-052 |

## Acessibilidade / performance

| Verificação | Resultado | Observações |
| --- | --- | --- |
| Erro inline com `aria-describedby`; `track city.id` | PASSOU | Verificado nos testes e no código |

## Bugs

| Bug | Severidade | Status |
| --- | --- | --- |
| nenhum | - | - |

## Conclusão

Todos os cenários de busca/escolha verdes. Nota: busca durante clima pendente mantém o skeleton até a busca terminar; o caso problemático (localizar durante clima pendente) é o BUG-001, registrado em task_08.
