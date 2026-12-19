---
status: fixed
severity: P3
provider: manual
provider_ref: REVIEW-005
---

# REVIEW-005 — Formatação Prettier

## Severidade

P3

## Arquivo / linha

`frontend/src/app/app.config.ts:12`, `frontend/src/app/weather/weather-skeleton.html`, `frontend/src/app/weather/weather-panel.spec.ts`, `frontend/src/index.html` (`app.config.server.ts` e `app.routes.server.ts` também)

## Problema

`npx prettier --check` acusa 6 arquivos fora de `.prettierrc` (`printWidth: 100`, `singleQuote`); `frontend.md` exige o Prettier do projeto. Parte vem do scaffold. `weather-panel.ts` traz um comentário "ponytail:" e um comentário de `onRetryWeather` que descreve `onSearch`, ambos enganosos.

## Evidência

Saída do `prettier --check`.

## Correção recomendada

Rodar `prettier --write` nos arquivos do incremento e ajustar os comentários.


## Evidência da correção

Ver `bugfix-report.md` (09). Gates: `./mvnw test` 119 verdes; `ng test` 45 verdes; `ng build` ok; prettier ok.
