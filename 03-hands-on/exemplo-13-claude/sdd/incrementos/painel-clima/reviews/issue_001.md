---
status: fixed
severity: P2
provider: manual
provider_ref: REVIEW-001
---

# REVIEW-001 — Skeleton fica preso quando a localização falha após cancelar um clima pendente

## Severidade

P2

## Arquivo / linha

`frontend/src/app/weather/weather-panel.ts:77-99` (`onLocate`), `:128-132` (`next`), `:138-143` (`loadWeather`)

## Problema

`onLocate()` chama `next()`, que cancela a requisição pendente (`pending.unsubscribe()`), mas não restaura a `view`. Se o clima de uma cidade está carregando (`view === 'loading'`, skeleton) e o Visitante do painel clica "Usar minha localização", a requisição é abortada e a `view` continua `'loading'`. Se a posição for negada, indisponível, estourar o timeout ou o navegador não tiver suporte, só `geoMessage` é definida e o skeleton (`aria-busy`) permanece indefinidamente, sem conteúdo nem "Tentar novamente". O mesmo vale para `onSearch` durante um clima pendente, até a busca terminar. O contrato pede que o conteúdo anterior seja mantido e que a busca continue disponível.

## Evidência

Leitura do código (rastreio): `onSelect(cidade)` → `view='loading'`; `onLocate()` → `next()` cancela o `getWeather` → callback de erro de geolocalização só chama `geoMessage.set(...)`. Nenhum teste cobre "localizar durante clima pendente" (SCN-050 cobre só busca pendente). Não reproduzi em navegador.

## Correção recomendada

Guardar a `view` anterior (ou o último estado terminal) e restaurá-la quando a ação que cancelou o clima falhar sem iniciar novo carregamento; ou tratar `onLocate` sem suporte/erro como `view` anterior. Adicionar teste: selecionar cidade (clima pendente) → clicar localização → negar → o skeleton não permanece.


## Evidência da correção

Ver `bugfix-report.md` (09). Gates: `./mvnw test` 119 verdes; `ng test` 45 verdes; `ng build` ok; prettier ok.
