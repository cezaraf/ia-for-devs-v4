# Integração

## Fluxo de dados obrigatório
- Navegador → backend (`/api/*`) → serviço externo.
- O frontend nunca chama nem conhece URLs de serviços externos; elas existem só no backend (`application.properties` + `<Provedor>Client`).

## Frontend ↔ backend
- `frontend/proxy.conf.json` mapeando `/api` → `http://localhost:8080`, referenciado em `angular.json` (`serve.options.proxyConfig`).
- O proxy vale só para `ng serve`: sem proxy no `server.ts`.
- `provideHttpClient(withFetch())` em `app.config.ts`.
- O serviço `<Funcionalidade>Api` usa sempre URL relativa `/api/...`.
- Sem CORS no backend.

## Backend ↔ serviço externo
- Chamadas com `RestClient` (`spring-boot-starter-restclient`, já no `pom.xml`) a partir do `RestClient.Builder` injetado (timeouts via `spring.http.clients.*`, ver `backend.md`).
- URLs montadas com `UriBuilder`/`queryParam`, nunca por concatenação.
- Tradução de falhas no `<Provedor>Client`:
  - Timeout → `UpstreamTimeoutException` (504): percorrer a cadeia de causas da `ResourceAccessException` e casar `java.net.SocketTimeoutException` ou `java.net.http.HttpTimeoutException` (o cliente JDK lança esta, inclusive `HttpConnectTimeoutException`).
  - Demais falhas (resposta 4xx/5xx, falha de conexão, JSON inválido ou sem os campos obrigatórios) → `UpstreamUnavailableException` (502).
- Sem retry e sem cache.
