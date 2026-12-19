# Relatório de QA — task_06

## Resumo

- Data: 2026-12-18
- Status: APROVADO
- Cenários verificados: SCN-036, 037, 038 PASSOU; SCN-039, 040 PASSOU (`@MANUAL-ONLY`, evidência manual do responsável)
- Bugs encontrados: nenhum

## Ambiente

- Comandos executados:
  - `cd frontend && npx ng test --watch=false` (3 arquivos, 43 testes verdes) e `npx ng build` (prerender de 1 rota concluído)
  - leitura de `weather-card.html`/`weather-skeleton.html` (mesma árvore, `min-h-90`, `md:grid-cols-3`, `motion-reduce:animate-none`)
- Dados de teste: Clima de Curitiba (23.4/24.1/65/11.9 NE/'Chuva fraca'/14:30); temperaturas 23.5, -2.6, -0.4.
- Dependências mockadas: HTTP (`HttpTestingController`).

## Cenários verificados

| Comportamento | Cenário | Fluxo | Resultado | Evidência |
| --- | --- | --- | --- | --- |
| Exibição do clima | SCN-036 | Placeholder `aria-busy` com 'Carregando clima' | PASSOU | `weather-panel.spec.ts` |
| Exibição do clima | SCN-037 | Cartão completo (+ caso `admin1` nulo) | PASSOU | `weather-panel.spec.ts` |
| Exibição do clima | SCN-038 | Arredondamento 24/-3/0 | PASSOU | `weather-panel.spec.ts` |
| Exibição do clima | SCN-039 | Layout 375px/768px, sem rolagem horizontal, alturas iguais >= 360px | PASSOU | `@MANUAL-ONLY`; apoio: classes `grid-cols-1 md:grid-cols-3` e `min-h-90` no código |
| Exibição do clima | SCN-040 | Pulsação desligada com movimento reduzido | PASSOU | `@MANUAL-ONLY`; apoio: `motion-reduce:animate-none` nos blocos do skeleton |

## Validação manual (`@MANUAL-ONLY`)

Evidência manual fornecida pelo responsável em 2026-12-18 e registrada abaixo.

### SCN-039

- Pré-condição: Backend e `ng serve` ativos; DevTools com emulação de dispositivo.
- Passos: Definir viewport 375px; buscar 'Curitiba'; observar o placeholder e depois o cartão (anotar altura de ambos e se há rolagem horizontal). Repetir em 768px.
- Resultado esperado: 375px: formulário empilhado, indicadores em 1 coluna; 768px: formulário em linha, indicadores em 3 colunas; sem rolagem horizontal; placeholder e cartão com a mesma altura (>= 360px).
- Evidência: Responsável: Cézar Augusto (responsável do incremento). Data: 2026-12-18. Passos: roteiro acima executado manualmente no navegador. Resultado: conforme o esperado (atestado pelo responsável no chat; sem medições numéricas anexadas).

### SCN-040

- Pré-condição: DevTools > Rendering > 'Emulate CSS prefers-reduced-motion: reduce' (ou SO com movimento reduzido).
- Passos: Disparar uma busca com a rede limitada (throttling 'Slow 3G') para manter o placeholder visível.
- Resultado esperado: Os blocos do placeholder não pulsam (sem animação de opacidade).
- Evidência: Responsável: Cézar Augusto (responsável do incremento). Data: 2026-12-18. Passos: roteiro acima executado manualmente no navegador. Resultado: conforme o esperado (atestado pelo responsável no chat; sem medições numéricas anexadas).

## Impactos contratuais

| Domínio | Impacto | Verificação | Resultado |
| --- | --- | --- | --- |
| clima | Exibição do clima atual no painel | Testes + inspeção de código | OK (exceto verificações manuais) |

## Cobertura backend/frontend

| Camada | Verificação | Resultado | Evidência |
| --- | --- | --- | --- |
| Frontend (cartão/skeleton) | `weather-panel.spec.ts` | PASSOU | Textos e arredondamento |
| Contrato frontend/backend | `Weather` do frontend x JSON real (`observedAt`, `temperature`, `apparentTemperature`, `relativeHumidity`, `windSpeed`, `windDirectionCardinal`, `weatherCode`, `description`, `icon`) | PASSOU | Campos idênticos aos obtidos por curl |

## Segurança e isolamento

| Verificação | Resultado | Observações |
| --- | --- | --- |
| n/a | n/a |  |

## Acessibilidade / performance

| Verificação | Resultado | Observações |
| --- | --- | --- |
| Skeleton com `aria-busy` e texto só para leitor de tela | PASSOU | SCN-036 |
| Layout responsivo / movimento reduzido | PASSOU | SCN-039/040 manual |

## Bugs

| Bug | Severidade | Status |
| --- | --- | --- |
| nenhum | - | - |

## Conclusão

Cenários automatizados e manuais (SCN-039/040) aprovados; sem defeito. Status APROVADO.
