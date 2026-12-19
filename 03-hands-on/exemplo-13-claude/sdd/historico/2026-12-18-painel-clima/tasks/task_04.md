---
status: completed
title: "Task 4.0: Shell do painel, design system e cliente da API"
type: frontend
complexity: medium
dependencies: []
---

# Task 4.0: Shell do painel, design system e cliente da API

## Feature atendida

- FEAT-005: Shell, identidade visual e acessibilidade

## Impacto contratual relacionado

- Domínio: clima
- Impacto: `sdd/incrementos/painel-clima/impacto-contratual/clima/contrato.md`
- Tipo de impacto: NOVO

## Camada e integração

- Tipo: `frontend`
- Backend afetado: Não se aplica
- Frontend afetado: `src/styles.css` (`@theme` + base com foco), `src/index.html`,
  `proxy.conf.json` + `angular.json` (`serve.options.proxyConfig`),
  `app.config.ts` (`provideHttpClient(withFetch())`), `app.html`/`app.ts`/`app.spec.ts`,
  `weather/weather.models.ts`, `weather/weather-api.ts` (+ spec) e
  `weather/weather-panel.ts/.html` inicial (h1 + mensagem inicial)
- Contrato entre camadas: `City`, `Weather` e URLs relativas `/api/cities`,
  `/api/weather` (contrato da TechSpec; backend nas tasks 01–03)

## Arquivo Gherkin relacionado

- `feature/004__task.feature`

## Visão geral

Troca o placeholder do Angular pelo painel "Clima", instala os tokens do
design system, o proxy de desenvolvimento e o único ponto de HTTP da
funcionalidade. Base de todas as tasks de frontend.

## Requisitos cobertos

- RNF-001, RNF-005, RNF-007, RNF-008, RNF-009, RNF-010
- Comportamento: Painel inicial e cliente da API

## Regras de negócio cobertas

- Nenhuma regra de negócio específica; cobre RNF-001 (navegador só fala com `/api/*`) e RNF-008 (textos pt-BR, título "Clima").

## Cenários BDD cobertos

- SCN-021: Painel inicial
- SCN-022: Cliente busca cidades por URL relativa
- SCN-023: Cliente busca clima por URL relativa
- SCN-024: Aba Network só mostra o backend e o Google Fonts (`@MANUAL-ONLY`)
- SCN-025: Foco visível por teclado (`@MANUAL-ONLY`)
- SCN-026: Contraste mínimo (`@MANUAL-ONLY`)

Justificativa `@MANUAL-ONLY` (ADR-005): jsdom não carrega fontes externas, não
calcula layout, foco visual nem contraste, e o projeto não pode adicionar
Playwright; verificação no QA (08) com navegador real. Apoio automatizado
(SCN-024): `grep -rniE "api\.open-meteo|geocoding-api|open-meteo\.com/" frontend/src`
sem ocorrências.

## Dependências

- Nenhuma

## Subtasks

- [x] 4.1 Definir `@theme` e `@layer base` (fundo, texto, fonte, `:focus-visible`) em `styles.css` exatamente como `design-system.md`; ajustar `index.html` (`lang="pt-BR"`, `<title>Clima</title>`, links do Google Fonts com `icon_names` da spec)
- [x] 4.2 Criar `weather.models.ts` e `WeatherApi` com URLs relativas; adicionar `provideHttpClient(withFetch())`, `proxy.conf.json` e `serve.options.proxyConfig`
- [x] 4.3 Criar `WeatherPanel` inicial (h1 "Clima", mensagem inicial, sem HTTP na inicialização) e trocar só o bloco placeholder do `app.html`, mantendo `<router-outlet />`
- [x] 4.4 Citar os `SCN-*` no nome dos testes (`it('SCN-0NN …')`), sem runner BDD (ADR-005)
- [x] 4.5 Implementar `weather-api.spec.ts` (`HttpTestingController`) e atualizar `app.spec.ts` para o h1 "Clima"
- [x] 4.6 Validar com `npx ng build` que o prerender conclui e que o HTML gerado contém "Clima"
- [x] 4.7 Validar estado inicial, acessibilidade (foco, contraste) e consumo do contrato backend por URLs relativas

## Detalhes de implementação

Consultar `techspec.md` (Frontend → Shell e configuração, Particularidades de
estilo, `WeatherApi`). Sem dependências npm novas; sem proxy no `server.ts`;
sem valores arbitrários do Tailwind.

## Critérios de sucesso

- SCN-021 a SCN-023 verdes; SCN-024 a SCN-026 listados para o QA.
- `cd frontend && npx ng test --watch=false` e `npx ng build` (com prerender) verdes.
- Nenhuma URL da Open-Meteo em `frontend/src`.

## Testes planejados

- TST-021: `app.spec.ts` + `weather-panel.spec.ts` — SCN-021, h1 "Clima", mensagem inicial, região `aria-live="polite"` e nenhuma requisição.
- TST-022: `weather-api.spec.ts` — SCN-022, `GET /api/cities` com `name`.
- TST-023: `weather-api.spec.ts` — SCN-023, `GET /api/weather` com `latitude`/`longitude`.
- TST-024: QA manual — SCN-024, aba Network (+ grep de apoio).
- TST-025: QA manual — SCN-025, foco por teclado.
- TST-026: QA manual — SCN-026, contraste AA (inclusive linha 2 dos itens da lista no hover).

## Fora de escopo

- Busca, lista, cartão, erro e localização (tasks 05–08).
- Novas rotas, i18n, CORS, proxy no `server.ts`.
