# ADR-001 — Contrato público `/api/cities` e `/api/weather` com validação manual no service

- Status: Aceito
- Data: 2026-12-18
- Incremento: painel-clima
- Critério: (b) cria contrato público; (a) escolha entre alternativas de validação

## Contexto

A spec (`prompt_3.md`) define dois endpoints novos com respostas de sucesso e
erros `ProblemDetail` com `detail` exato por endpoint. `backend.md` exige
validação manual no service, sem `spring-boot-starter-validation`. Parâmetros
ausentes ou não numéricos seriam detectados pelo Spring antes do service
(`MissingServletRequestParameterException`, `MethodArgumentTypeMismatchException`),
o que obrigaria escolher o `detail` pelo nome do parâmetro no exception handler.

## Decisão

- Publicar `GET /api/cities?name=` → `CityResponse[]` (0–5) e
  `GET /api/weather?latitude=&longitude=` → `WeatherResponse`, nomes de campo
  idênticos à spec, sem versionamento de URL (contrato inicial, consumidor único
  no mesmo repositório).
- O controller recebe `name`, `latitude` e `longitude` como `String` com
  `required = false`; o `WeatherService` faz trim, parse, faixa e lança
  `ResponseStatusException(BAD_REQUEST, <detail da spec>)`.
- Erros sempre em `application/problem+json` via `WeatherExceptionHandler`
  (global, estende `ResponseEntityExceptionHandler`).

## Alternativas consideradas

- Parâmetros tipados (`double`) + sobrescrever `handleMissingServletRequestParameter`
  e `handleTypeMismatch` escolhendo o `detail` pelo nome do parâmetro: valida em
  dois lugares e acopla o handler aos endpoints.
- Bean Validation: proibido por `backend.md`.

## Consequências

- Todos os 400 nascem num único ponto e têm o texto exato; testes de 400 ficam no
  `WeatherServiceTest` e no `WeatherControllerTest`.
- O controller não documenta tipos numéricos na assinatura; o contrato fica neste
  ADR, na TechSpec e no impacto contratual `clima`.
- Mudança futura de formato exige novo incremento com impacto `ALTERADO`.
