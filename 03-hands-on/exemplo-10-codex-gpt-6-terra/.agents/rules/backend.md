# Backend (Spring Boot 4.0.6, Java 25)

## Camadas e responsabilidades
- `<X>Controller`: só recebe parâmetros e delega ao service. Sem validação, regra ou mapeamento.
- `<X>Service`: valida a entrada, orquestra as chamadas e mapeia os dados externos para os DTOs de resposta (ex.: códigos → descrição pt-BR + ícone, graus → ponto cardeal).
- `<Provedor>Client`: única classe que conhece URLs e JSON do serviço externo; traduz falhas upstream em `UpstreamUnavailableException`/`UpstreamTimeoutException` (ver `integration.md`).
- `<X>ExceptionHandler`: `@RestControllerAdvice` estendendo `ResponseEntityExceptionHandler`; converte tudo em `ProblemDetail` (ver `error-handling.md`).

## Código
- DTOs como `record`.
- Mapeamentos fechados (tabelas de códigos) como `enum`.
- Validação de parâmetros manual no service; não adicionar `spring-boot-starter-validation`.
- Sem configuração de CORS (o frontend usa proxy; ver `integration.md`).

## Configuração (`application.properties`)
- URL base de cada serviço externo em chave própria: `<provedor>.<api>.base-url=<url>` (valores na spec da funcionalidade).
- Timeouts pelas propriedades nativas do Spring Boot 4, aplicadas ao `RestClient.Builder` auto-configurado (o cliente detectado neste classpath é o JDK `HttpClient`):
  - `spring.http.clients.connect-timeout=3s`
  - `spring.http.clients.read-timeout=5s`
