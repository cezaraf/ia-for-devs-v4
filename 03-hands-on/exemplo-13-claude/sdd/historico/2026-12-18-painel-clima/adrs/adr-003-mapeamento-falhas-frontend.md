# ADR-003 — Mensagem de falha guiada pela presença de `ProblemDetail`

- Status: Aceito
- Data: 2026-12-18
- Incremento: painel-clima
- Critério: (a) escolha entre alternativas; desvio consciente de `error-handling.md`

## Contexto

`error-handling.md` associa "Não foi possível conectar ao servidor." ao status 0.
Medição em 2026-12-18 (Angular 21.2.13, `ng serve` com proxy para porta fechada):
o proxy Vite responde `500 Internal Server Error`, `Content-Type: text/plain`,
corpo vazio — o status 0 nunca chega ao app com backend desligado. O critério de
aceite da spec exige essa mensagem com o backend desligado, e a spec prevalece
sobre as regras.

## Decisão

No `WeatherPanel`, o erro é classificado primeiro pelo corpo:

1. Corpo é `ProblemDetail` (objeto com `status` numérico) → 504: "O serviço de
   clima demorou para responder. Tente novamente."; 400: `detail`; demais
   (502, 500 …): "Serviço de clima indisponível. Tente novamente em instantes.".
2. Sem `ProblemDetail` (status 0, ou resposta gerada por proxy/gateway) →
   "Não foi possível conectar ao servidor.".

## Alternativas consideradas

- Só status 0: falha no critério de aceite em desenvolvimento.
- Tratar 500 como conexão: confundiria um 500 legítimo do backend (que tem
  `ProblemDetail`) com backend fora.

## Consequências

- Funciona para qualquer proxy que responda sem `ProblemDetail` (500, 502, 503).
- Depende de o backend sempre responder erros em `ProblemDetail` (garantido pelo
  catch-all do `WeatherExceptionHandler`).
- Testes cobrem status 0 e `500 text/plain` vazio.
