---
status: completed
title: "Task 6.0: Exibição do clima atual no painel"
type: frontend
complexity: medium
dependencies:
  - task_05
---

# Task 6.0: Exibição do clima atual no painel

## Feature atendida

- FEAT-002: Exibição do clima atual

## Impacto contratual relacionado

- Domínio: clima
- Impacto: `sdd/incrementos/painel-clima/impacto-contratual/clima/contrato.md`
- Tipo de impacto: NOVO

## Camada e integração

- Tipo: `frontend`
- Backend afetado: Não se aplica (consome `GET /api/weather` da task_03)
- Frontend afetado: `WeatherCard` (`weather-card.ts/.html`), `WeatherSkeleton`
  (`weather-skeleton.ts/.html`), `WeatherPanel` (renderização de `loading` e
  `success`)
- Contrato entre camadas: `Weather` de `/api/weather`

## Arquivo Gherkin relacionado

- `feature/006__task.feature`

## Visão geral

Mostra o placeholder durante o carregamento e o cartão com temperatura,
condição, indicadores, horário local e crédito à Open-Meteo, com layout
responsivo e alturas iguais.

## Requisitos cobertos

- RF-004, RF-006
- RNF-005, RNF-006, RNF-007
- Comportamento: Exibição do clima atual no painel

## Regras de negócio cobertas

- BR-009: Unidades fixas (°C, km/h, %) e horário local.
- BR-010: Temperatura arredondada para inteiro com "°C".
- BR-017: Crédito "Dados: Open-Meteo.com (CC BY 4.0)" em texto simples, com espaço reservado no placeholder.

## Cenários BDD cobertos

- SCN-036: Placeholder durante o carregamento do clima
- SCN-037: Cartão de clima completo
- SCN-038: Arredondamento da temperatura
- SCN-039: Layout por largura de tela (`@MANUAL-ONLY`)
- SCN-040: Pulsação desligada com movimento reduzido (`@MANUAL-ONLY`)

Justificativa `@MANUAL-ONLY` (ADR-005): jsdom não calcula layout, altura,
rolagem nem media queries de movimento; sem Playwright no projeto; verificação
no QA (08) em 375px e 768px.

## Dependências

- task_05

## Subtasks

- [x] 6.1 Implementar `WeatherCard` (inputs `weather`, `city`, `latitude`, `longitude`; `computed` de título, subtítulo, arredondamentos e `observedAt.slice(11, 16)`; crédito em `text-caption text-text-muted`)
- [x] 6.2 Implementar `WeatherSkeleton` com a mesma árvore, tokens de texto e `&nbsp;` do cartão, `aria-busy`, "Carregando clima" e `motion-reduce:animate-none`
- [x] 6.3 Renderizar `loading`/`success` no `WeatherPanel`; aplicar `min-h-90`, grade `grid-cols-1 md:grid-cols-3` e ícones com `text-icon!`/`text-icon-lg!`
- [x] 6.4 Citar os `SCN-*` no nome dos testes (`it('SCN-0NN …')`), sem runner BDD (ADR-005)
- [x] 6.5 Implementar em `weather-panel.spec.ts` os testes de placeholder, cartão completo e arredondamento
- [x] 6.6 Validar estados de UI, ícones `aria-hidden`, caixa alta só por CSS e consumo do contrato `Weather`

## Detalhes de implementação

Consultar `techspec.md` (Frontend → `WeatherCard`, `WeatherSkeleton`,
Particularidades de estilo).

## Critérios de sucesso

- SCN-036 a SCN-038 verdes; SCN-039 e SCN-040 listados para o QA.
- `cd frontend && npx ng test --watch=false` e `npx ng build` verdes.

## Testes planejados

- TST-036: `weather-panel.spec.ts` — SCN-036, placeholder com `aria-busy` e "Carregando clima".
- TST-037: `weather-panel.spec.ts` — SCN-037, todos os textos do cartão de Curitiba; caso adicional com `admin1` nulo exibindo só o país (subtítulo sem partes nulas, TechSpec/AUD-003).
- TST-038: `weather-panel.spec.ts` — SCN-038, 23.5 → "24°C", -2.6 → "-3°C", -0.4 → "0°C".
- TST-039: QA manual — SCN-039, 375px/768px e alturas iguais.
- TST-040: QA manual — SCN-040, movimento reduzido.

## Fora de escopo

- "Sua localização" (task_08); erros (task_07); previsão de dias futuros e seletor de unidade.
