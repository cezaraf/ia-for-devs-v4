---
status: fixed
severity: P3
provider: manual
provider_ref: REVIEW-003
---

# REVIEW-003 — A11y/ícones: mensagem de localização fora de região viva; ícones sem uso no `index.html`

## Severidade

P3

## Arquivo / linha

`frontend/src/app/weather/weather-panel.html:11-13`; `frontend/src/index.html:12`

## Problema

1. `geoMessage` é renderizada num `<p>` fora do `<section aria-live="polite">`; leitores de tela não anunciam "Permissão de localização negada..." (o foco não se move). `accessibility.md` pede região de resultado com `aria-live`.
2. `icon_names` inclui `my_location` e `search`, que nenhum template usa. `design-system.md` exige "exatamente os ícones usados" (a lista vem da TechSpec).

## Evidência

Leitura dos templates; `grep -rn "my_location\|>search<" frontend/src/app` sem resultado.

## Correção recomendada

Mover a mensagem para dentro da região viva (ou `role="status"`) sem usar `role="alert"` (o contrato proíbe componente de erro). Remover `my_location` e `search` de `icon_names` ou usá-los nos botões (isso exige mudar a spec).


## Evidência da correção

Ver `bugfix-report.md` (09). Gates: `./mvnw test` 119 verdes; `ng test` 45 verdes; `ng build` ok; prettier ok.
