---
status: fixed
severity: P3
provider: manual
provider_ref: REVIEW-004
---

# REVIEW-004 — Backend: valores fora do esperado viram 500 ou passam na validação

## Severidade

P3

## Arquivo / linha

`backend/src/main/java/com/cezar/dev/airquality/weather/WeatherService.java:36-44` e `:53-55`

## Problema

- `Double.parseDouble` aceita sufixos (`"10d"`, `"10f"`) e notação hexadecimal de ponto flutuante; a spec fala em "não numérico".
- `toCardinal` com graus negativos vindos do provedor dá índice negativo (`Math.round(-50/45) % 8 = -1`), lança `ArrayIndexOutOfBoundsException` e a resposta vira 500 "Erro interno do servidor." em vez de 502 (dado inválido do provedor, BR-014). O catch-all ainda registra a exceção em `ERROR`.

## Evidência

Leitura do código; nenhum teste cobre esses valores.

## Correção recomendada

Validar `windDirection` em [0, 360] no client (senão `UpstreamUnavailableException`) ou usar `Math.floorMod`. Rejeitar sufixos com regex simples ou `new BigDecimal(value.trim())`.


## Evidência da correção

Ver `bugfix-report.md` (09). Gates: `./mvnw test` 119 verdes; `ng test` 45 verdes; `ng build` ok; prettier ok.
