# ADR-002 — `OpenMeteoClient` com um `RestClient` e filtro de locais habitados no client

- Status: Aceito
- Data: 2026-12-18
- Incremento: painel-clima
- Critério: (a) escolha entre alternativas de arquitetura

## Contexto

O client consulta duas URLs base (Geocoding e Forecast), é a única classe que
conhece URLs e JSON da Open-Meteo e precisa ser testado com
`MockRestServiceServer` (`@RestClientTest`), que se liga ao `RestClient.Builder`
auto-configurado. A spec não diz se o filtro `feature_code` `PPL*` e o limite de
5 ficam no client ou no service.

## Decisão

- Um único `RestClient` criado com `builder.build()`; a URL base vai por chamada
  em `uri(baseUrl, uriBuilder -> ...)` e os valores do visitante entram como
  variáveis de URI (codificação estrita).
- `searchCities` devolve `List<CityResponse>` já filtrada (`PPL*`) e limitada (5,
  ordem da API): `feature_code` é semântica do provedor.
- `fetchCurrent` devolve o record aninhado `CurrentConditions` com valores brutos;
  o `WeatherService` faz o mapeamento WMO/dia-noite e graus → ponto cardeal
  (exigido por `backend.md`).
- Records do JSON externo ficam aninhados e privados no client.

## Alternativas consideradas

- Dois `RestClient` com `baseUrl` distintos a partir de `builder.clone()`: risco de
  o `MockRestServiceServer` do `@RestClientTest` não interceptar o clone.
- Client devolver a lista crua e o service filtrar `PPL*`: espalha conhecimento do
  formato da Open-Meteo pelo service.

## Consequências

- Testes do filtro/limite ficam no `OpenMeteoClientTest`; testes de mapeamento
  ficam no `WeatherServiceTest`.
- Trocar de provedor afeta só o client (o service depende de `CityResponse` e
  `CurrentConditions`).
