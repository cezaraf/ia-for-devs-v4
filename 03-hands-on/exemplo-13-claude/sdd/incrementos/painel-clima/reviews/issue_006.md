---
status: fixed
severity: P3
provider: manual
provider_ref: REVIEW-006
---

# REVIEW-006 — Regex de coordenadas com backtracking quadrático (CPU em endpoint público)

## Severidade

P3

## Arquivo / linha

`backend/src/main/java/com/cezar/dev/airquality/weather/WeatherService.java:15` (`NUMBER`), usado em `:41`

## Problema

A regex introduzida na correção do BUG-003 (`[+-]?(\d+\.?\d*|\.\d+)([eE][+-]?\d+)?`) tem `\d+` seguido de `\d*` (separados por `\.?` opcional): em entrada só de dígitos terminada por caractere inválido, o backtracking é O(n²). `latitude`/`longitude` não têm limite de tamanho (a validação de tamanho é só do `name`), então uma requisição anônima de ~8 KB (limite do Tomcat) consome CPU desproporcional. Impacto limitado e sem corrupção; o endpoint não tem autenticação nem rate limit (fora de escopo da spec).

## Evidência

Medição local isolada (jshell/`java R.java`, só a regex): `"1"*2000+"x"` 42 ms; `*8000` 531 ms; `*16000` 2308 ms.

## Correção recomendada

Quantificadores possessivos (`\d++\.?+\d*+`) ou rejeitar antes da regex valores com mais de ~32 caracteres (mesmo 400 de coordenadas). Teste de regressão: 5000 dígitos + `x` devolve 400 rapidamente.


## Evidência da correção

Limite de 32 caracteres antes da regex em `WeatherService.parse`; teste `REVIEW-006 coordenada gigante -> 400 rápido`. `./mvnw test`: 121 verdes.
