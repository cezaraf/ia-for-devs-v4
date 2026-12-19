---
status: fixed
severity: P3
provider: manual
provider_ref: REVIEW-007
---

# REVIEW-007 — Outros erros do Spring ainda expõem mensagem em inglês no `detail` (405 e similares)

## Severidade

P3

## Arquivo / linha

`backend/src/main/java/com/cezar/dev/airquality/weather/WeatherExceptionHandler.java:30-35`

## Problema

A correção do BUG-004 trata só `NoResourceFoundException`. Os demais erros de infraestrutura tratados por `ResponseEntityExceptionHandler` (405, 406, 415, etc.) seguem com o `detail` padrão do Spring em inglês, o que contraria `error-handling.md` ("detail em pt-BR") e o espírito de "nunca expor mensagem de exceção". O contrato (SCN-019/linha 102) exige só `problem+json`, então não há violação de SCN.

## Evidência

Teste temporário (removido) com `POST /api/cities` em `@WebMvcTest`: `{"detail":"Method 'POST' is not supported.","instance":"/api/cities","status":405,"title":"Method Not Allowed"}`.

## Correção recomendada

Sobrescrever `handleExceptionInternal` (ponto único) para substituir `detail` de `ProblemDetail` por texto fixo pt-BR conforme o status, ou tratar 405 explicitamente; manter o 404 atual. Adicionar teste de 405 com `detail` fixo.


## Evidência da correção

`WeatherExceptionHandler.handleExceptionInternal` fixa o detail pt-BR dos 4xx de infraestrutura (exceto 400); teste `REVIEW-007 ... 405` e `notFound`. `./mvnw test`: 121 verdes.
