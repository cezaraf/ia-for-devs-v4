# Testes

## Backend
- `<Provedor>Client`/`<X>Service` com `MockRestServiceServer`; cobrir no mínimo: sucesso, resposta vazia/ausente, 5xx → 502, JSON inválido → 502, timeout → 504 e os mapeamentos do service.
- Teste os dois tipos de timeout (`java.net.SocketTimeoutException` e `java.net.http.HttpTimeoutException`).
- `<X>Controller` com `MockMvc`: 200, 400s, 502 e 504 em `ProblemDetail` (`application/problem+json` + `detail` exato).
- Nenhum teste chama o serviço externo real.

## Frontend (Vitest)
- `<Funcionalidade>Api` com `HttpTestingController`: URL relativa e parâmetros corretos.
- Componente container: validação sem requisição, cada estado relevante, erro + "Tentar novamente".
- Manter `app.spec.ts` coerente com o shell (ex.: h1 atual).

## Definição de pronto
- `./mvnw test`, `npx ng test --watch=false` e `npx ng build` passam (inclusive o prerender).
- `GET /healthcheck` continua respondendo "OK".
