# Especificação técnica

## Relação com incremento SDD

- Brief: `sdd/incrementos/painel-clima/brief.md`
- PRD: `sdd/incrementos/painel-clima/prd.md`
- Insumo técnico do solicitante: `prompt_3.md` (`<requirements>`, `<api_contracts>`)
  e regras `.agents/rules/*.md`
- Contexto do projeto consultado: Não existe
- Contratos vivos consultados: nenhum (`sdd/contratos/` inexistente)
- Impactos contratuais previstos:
  `sdd/incrementos/painel-clima/impacto-contratual/clima/contrato.md`
- ADRs: `sdd/incrementos/painel-clima/adrs/adr-001` a `adr-005`

## Resumo executivo

Feature full-stack, sem persistência. O backend Spring Boot 4.0.6 (Java 25) ganha
o pacote `com.cezar.dev.airquality.weather` com dois endpoints públicos
(`GET /api/cities` e `GET /api/weather`) que consultam a Open-Meteo por um único
`RestClient`, validam a entrada no service e convertem toda falha em
`ProblemDetail`. O frontend Angular 21.2 (zoneless, SSR com prerender) troca o
placeholder do shell pelo container `WeatherPanel`, que orquestra cinco
componentes apresentacionais e o serviço `WeatherApi`. O navegador fala só com
`/api/*`; no desenvolvimento, o `ng serve` encaminha `/api` ao backend por
`proxy.conf.json`.

Decisões principais:
- Parâmetros HTTP recebidos como `String` e validados só no `WeatherService`,
  para que todo 400 tenha o `detail` exato da spec (ADR-001).
- `OpenMeteoClient` com um `RestClient`, URL base por chamada e valores do
  visitante como variáveis de URI; o filtro `PPL*`/limite 5 fica no client
  (ADR-002).
- Falha sem corpo `ProblemDetail` vira "Não foi possível conectar ao
  servidor." — inclusive o `500 text/plain` que o proxy do `ng serve` devolve
  com o backend desligado (verificado em 2026-12-18) (ADR-003).
- Concorrência no container: uma `Subscription` pendente cancelada a cada nova
  ação + contador de sequência para descartar posição de geolocalização
  obsoleta (ADR-004).
- Rastreabilidade de `SCN-*` pelo nome do teste (JUnit `@DisplayName`, Vitest
  `it`), sem runner BDD (ADR-005).

## Arquitetura do sistema

### Componentes

Backend (`backend/src/main/java/com/cezar/dev/airquality/weather/`):
- **`WeatherController`** — mapeia `GET /api/cities` e `GET /api/weather`;
  repassa os parâmetros brutos ao service.
- **`WeatherService`** — valida parâmetros (400), chama o client e mapeia o
  clima atual para `WeatherResponse` (condição via `WeatherCondition`, graus →
  ponto cardeal).
- **`OpenMeteoClient`** — única classe com URLs e JSON da Open-Meteo; filtra
  `PPL*`, limita a 5, detecta dados incompletos e traduz falhas em
  `UpstreamUnavailableException`/`UpstreamTimeoutException`.
- **`WeatherCondition`** — enum com a tabela WMO → descrição pt-BR + ícone
  dia/noite.
- **`CityResponse`**, **`WeatherResponse`** — records de resposta.
- **`UpstreamUnavailableException`**, **`UpstreamTimeoutException`** —
  `RuntimeException` sem mensagem do upstream.
- **`WeatherExceptionHandler`** — `@RestControllerAdvice` global estendendo
  `ResponseEntityExceptionHandler`.

Frontend (`frontend/src/app/weather/`):
- **`WeatherPanel`** (container) — estado, chamadas ao `WeatherApi`,
  geolocalização, concorrência e "Tentar novamente".
- **`CitySearch`**, **`CityResultList`**, **`WeatherCard`**, **`WeatherError`**,
  **`WeatherSkeleton`** — apresentacionais (`input()`/`output()`, sem HTTP).
- **`WeatherApi`** — único ponto de HTTP.
- **`weather.models.ts`** — `City`, `Weather`.

### Fluxo de dados

1. Busca: `CitySearch` valida (trim, ≥ 2) e emite `searchSubmitted(nome)` →
   `WeatherPanel` → `WeatherApi.searchCities` → `GET /api/cities?name=` →
   `WeatherService.searchCities` (valida) → `OpenMeteoClient.searchCities` →
   Geocoding → filtro `PPL*` + 5 primeiros → `List<CityResponse>` → JSON.
2. Resolução no container: 0 → `empty`; 1 → carrega clima; >1 → `choosing`
   até `citySelected`.
3. Clima: `WeatherApi.getWeather(lat, lon)` → `GET /api/weather` →
   `WeatherService.getWeather` (parse + faixa) → `OpenMeteoClient.fetchCurrent`
   → Forecast → `CurrentConditions` → mapeamento → `WeatherResponse` → JSON →
   `WeatherCard`.
4. Localização: clique → `navigator.geolocation.getCurrentPosition` →
   coordenadas → passo 3 com `city = null`.
5. Persistência: nenhuma. Nada é armazenado em banco, cache, log ou storage.

### Fronteiras backend/frontend

- **Backend** — endpoints `GET /api/cities` e `GET /api/weather`; sem
  persistência, sem autenticação, sem CORS; erros sempre em
  `application/problem+json`.
- **Frontend** — rota única `**` (prerender); `App` renderiza
  `<app-weather-panel />` + `<router-outlet />`; estado em signals no
  container; cliente HTTP só em `WeatherApi` com URLs relativas.
- **Contratos compartilhados** — JSON de `CityResponse`/`City` e
  `WeatherResponse`/`Weather` (mesmos nomes de campo), `ProblemDetail` nos
  erros. Sem versionamento (contrato inicial, consumidor único no mesmo
  repositório).

## Arquitetura de implementação

### Backend

Configuração (`backend/src/main/resources/application.properties`):

```properties
openmeteo.geocoding.base-url=https://geocoding-api.open-meteo.com
openmeteo.forecast.base-url=https://api.open-meteo.com
spring.http.clients.connect-timeout=3s
spring.http.clients.read-timeout=5s
```

Propriedades conferidas no metadata do `spring-boot-http-client` 4.0.6. Sem
Apache HttpClient/Jetty/Reactor no classpath, o `RestClient.Builder`
auto-configurado usa o JDK `HttpClient`: timeout de conexão lança
`HttpConnectTimeoutException`, timeout de leitura `HttpTimeoutException`, ambos
embrulhados em `ResourceAccessException`.

`WeatherController`:
- `@GetMapping("/api/cities") List<CityResponse> cities(@RequestParam(required = false) String name)`.
- `@GetMapping("/api/weather") WeatherResponse weather(@RequestParam(required = false) String latitude, @RequestParam(required = false) String longitude)`.
- Sem validação nem mapeamento (ADR-001).

`WeatherService`:
- `searchCities(String name)`: `null` ou `trim().length()` fora de 2–100 →
  `ResponseStatusException(BAD_REQUEST, "O parâmetro 'name' deve ter entre 2 e 100 caracteres.")`;
  senão `client.searchCities(name.trim())`.
- `getWeather(String latitude, String longitude)`: `null`, não numérico
  (`NumberFormatException` de `Double.parseDouble(trim)`), `NaN`, infinito ou
  fora de [-90, 90] / [-180, 180] → `ResponseStatusException(BAD_REQUEST,
  "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.")`.
  A checagem de faixa (`v >= -90 && v <= 90`) já rejeita `NaN` e infinitos.
- Mapeamento: `WeatherCondition c = WeatherCondition.fromCode(code)` →
  `new WeatherResponse(time, temperature, apparentTemperature, relativeHumidity,
  windSpeed, toCardinal(windDirection), code, c.description(), c.icon(isDay))`.
- `static String toCardinal(double degrees)`: índice
  `(int) (Math.round(degrees / 45) % 8)` sobre
  `{"N","NE","L","SE","S","SO","O","NO"}` (graus da Open-Meteo em [0, 360];
  360 → N; 22,5 → NE por arredondamento half-up).

`OpenMeteoClient` (`@Component`):
- Construtor recebe `RestClient.Builder` e as duas URLs base
  (`@Value("${openmeteo.geocoding.base-url}")`,
  `@Value("${openmeteo.forecast.base-url}")`); cria um único
  `RestClient restClient = builder.build()` (ADR-002).
- `List<CityResponse> searchCities(String name)`:
  `restClient.get().uri(geocodingBaseUrl, b -> b.path("/v1/search").queryParam("name", "{name}").queryParam("count", 10).queryParam("language", "pt").queryParam("format", "json").build(name))`.
  Valor do visitante sempre como variável de URI (codificação estrita: `&`,
  `+`, `,`, espaço e acentos não quebram a query). Corpo em record aninhado
  privado `GeocodingResponse(List<GeocodingResult> results)`; `results` nulo →
  `List.of()`; descarta itens com `feature_code` nulo ou sem prefixo `PPL`;
  item `PPL*` sem `id`, `name`, `latitude` ou `longitude` → 502 (incompleto);
  mantém a ordem e aplica `limit(5)`.
- `CurrentConditions fetchCurrent(double latitude, double longitude)`:
  `uri(forecastBaseUrl, b -> b.path("/v1/forecast").queryParam("latitude", "{lat}").queryParam("longitude", "{lon}").queryParam("current", "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,wind_direction_10m,weather_code,is_day").queryParam("timezone", "auto").build(lat, lon))`,
  com `lat`/`lon` formatados por `BigDecimal.valueOf(v).toPlainString()` (evita
  notação científica como `1.0E-5`). `current` nulo ou qualquer campo usado
  nulo → 502. Retorna record aninhado público
  `CurrentConditions(String time, double temperature, double apparentTemperature, int relativeHumidity, double windSpeed, double windDirection, int weatherCode, boolean day)`.
- Records JSON externos aninhados e privados, com `@JsonProperty` nos campos
  snake_case (`feature_code`, `temperature_2m`, `weather_code`, `is_day` …),
  componentes em tipos boxed para detectar ausência e
  `@JsonIgnoreProperties(ignoreUnknown = true)` (Jackson 3 do Boot 4; não
  depender do default de propriedades desconhecidas).
- Tradução de falhas num helper privado em torno de cada chamada:
  - `ResourceAccessException` → percorre `getCause()` até o fim; se algum for
    `java.net.SocketTimeoutException` ou `java.net.http.HttpTimeoutException`
    (inclui `HttpConnectTimeoutException`) → `UpstreamTimeoutException`; senão
    → `UpstreamUnavailableException`.
  - Qualquer outro `RestClientException` (4xx/5xx inclusive 429, JSON
    inválido) → `UpstreamUnavailableException`.
  - Dados incompletos detectados após desserializar → `UpstreamUnavailableException`.

`WeatherCondition`: uma constante por código WMO da tabela do PRD (BR-007),
com `Set`/varargs de código, `description`, `dayIcon`, `nightIcon`;
`fromCode(int)` com fallback `UNKNOWN` ("Condição desconhecida", `cloud`);
`icon(boolean isDay)`.

Records:
- `CityResponse(long id, String name, String admin2, String admin1, String country, double latitude, double longitude)`.
- `WeatherResponse(String observedAt, double temperature, double apparentTemperature, int relativeHumidity, double windSpeed, String windDirectionCardinal, int weatherCode, String description, String icon)`;
  `observedAt` repassa `current.time` como `String` (ex.: `"2026-12-15T14:30"`),
  sem conversão para `LocalDateTime` (evita reformatação com segundos).

`WeatherExceptionHandler` (`@RestControllerAdvice` global, estende
`ResponseEntityExceptionHandler`):
- `UpstreamUnavailableException` → `ProblemDetail.forStatusAndDetail(BAD_GATEWAY, "Serviço de clima indisponível.")`.
- `UpstreamTimeoutException` → `ProblemDetail.forStatusAndDetail(GATEWAY_TIMEOUT, "O serviço de clima não respondeu a tempo.")`.
- `ResponseStatusException` (400 do service) e exceções do Spring MVC (404,
  405 …) → tratadas pela classe base, que já gera `ProblemDetail` com o
  `reason` como `detail`.
- `Exception` (não previsto) → `ProblemDetail` 500 com detail genérico "Erro
  interno do servidor.", registrando a exceção em log `ERROR` (exigido por
  `error-handling.md`: toda resposta de erro em `ProblemDetail`; texto não
  definido na spec, sem dado do visitante).
- `instance` é preenchido pelo Spring MVC 7.0.7 com o path da requisição
  (`HttpEntityMethodProcessor`); `type` fica `about:blank`. Media type
  `application/problem+json`.

`HealthCheckController` não é tocado.

### Frontend

Shell e configuração:
- `frontend/proxy.conf.json`: `{ "/api": { "target": "http://localhost:8080", "secure": false } }`;
  `angular.json` → `projects.air-quality.architect.serve.options.proxyConfig: "proxy.conf.json"`
  (a chave `options` ainda não existe em `serve`).
- `app.config.ts`: adicionar `provideHttpClient(withFetch())`.
- `app.html`: substituir só o bloco placeholder (incluindo o `<style>`) por
  `<app-weather-panel />`, mantendo `<router-outlet />`; `app.ts` importa
  `WeatherPanel`.
- `index.html`: `lang="pt-BR"`, `<title>Clima</title>`, preconnects e os dois
  links do Google Fonts de `design-system.md`; `icon_names=air,bedtime,cloud,error,foggy,humidity_percentage,my_location,partly_cloudy_day,partly_cloudy_night,rainy,refresh,search,sunny,thermostat,thunderstorm,weather_mix,weather_snowy`.
- `styles.css`: `@import 'tailwindcss';` + `@theme` exatamente como
  `design-system.md` (zera namespaces e define cores, fonte, pesos,
  `--breakpoint-md: 48rem`, `--container-page: 75rem`, `--spacing: 4px`,
  raios 0 e os 10 tokens `--text-*` com `--line-height`; `--text-label` com
  `--letter-spacing` e `--font-weight`). `@layer base`: `body` com
  `var(--color-bg)`, `var(--color-text)`, `var(--font-sans)`; regra única
  `:focus-visible { outline: 2px solid var(--color-focus); outline-offset: 2px; }`
  para todos os controles.

Particularidades de estilo (sem valores arbitrários):
- Alturas e mínimos exigidos pela spec expressos por utilitários derivados de
  `--spacing`: controles `h-14` (56px), card/skeleton `min-h-90` (360px). Os
  valores vêm da spec/design system; nenhum `[...]` nem token novo.
- O CSS do Google Fonts declara `.material-symbols-sharp { font-size: 24px }`
  fora de camadas, o que vence utilitários em `@layer utilities`; ícones
  usam o modificador important do Tailwind 4 (`text-icon!`, `text-icon-lg!`).
- Larguras de blocos do skeleton em frações (`w-1/2`, `w-1/3`, `w-2/3`); ícone
  `w-12`.
- Caixa alta só com `uppercase`; `motion-reduce:animate-none` no skeleton.

`WeatherApi` (`@Injectable({ providedIn: 'root' })`, `inject(HttpClient)`):
- `searchCities(name: string): Observable<City[]>` → `GET /api/cities` com
  `params: { name }`.
- `getWeather(latitude: number, longitude: number): Observable<Weather>` →
  `GET /api/weather` com `params: { latitude, longitude }` (precisão total).

`WeatherPanel` (`app-weather-panel`, container, `OnPush`):
- Estado: `view = signal<'idle' | 'choosing' | 'empty' | 'loading' | 'success' | 'error'>('idle')`,
  `searching = signal(false)`, `locating = signal(false)`, `cities`,
  `weather`, `place` (`{ city: City | null; latitude; longitude }`),
  `query` (termo exibido na mensagem vazia), `errorMessage`, `geoMessage`.
  O estado `searching` da spec é o booleano `searching` com a `view` anterior
  preservada ("conteúdo anterior mantido"); `locating` é paralelo.
- `onSearch(name)`, `onSelect(city)`, `onLocate()`, `onRetry()`; privados
  `loadWeather(place)`, `fail(error, retry)`; `retry: (() => void) | null`
  guarda a última ação que falhou com os mesmos parâmetros.
- Concorrência (ADR-004): `pending?: Subscription` cancelado antes de cada nova
  requisição (o `FetchBackend` aborta a chamada); `seq` incrementado em
  `onSearch`, `onSelect`, `onLocate` e `onRetry`; o callback de posição só carrega o clima
  se o seu `seq` ainda é o atual. `DestroyRef.onDestroy` cancela o pendente.
- Liberação dos indicadores de progresso (auditoria 04, AUD-002): `searching`
  volta a `false` sempre que a busca pendente termina, falha **ou é cancelada**
  por uma ação mais nova (escolha na lista ainda visível, "Tentar novamente",
  localização) — ex.: `finalize` na assinatura da busca que só zera
  `searching` se o `seq` capturado por ela ainda é o atual (o `finalize` também
  roda no `unsubscribe()`; sem a guarda, cancelar a busca A ao iniciar a busca
  B zeraria o `searching` de B); `locating` volta a `false` em todo callback de `getCurrentPosition`
  (sucesso, erro ou posição obsoleta descartada por `seq`). Sem isso o "Buscar"
  ficaria desabilitado e o Enter no campo não enviaria o formulário (submissão
  implícita não ocorre com o botão padrão desabilitado).
- `geoMessage` é limpo a cada nova ação (`onSearch`, `onSelect`, `onLocate`,
  `onRetry`), para que uma mensagem de localização antiga não conviva com o
  resultado de uma ação mais nova.
- Geolocalização só em `onLocate()`: sem `'geolocation' in navigator` →
  `geoMessage` "Não foi possível obter sua localização."; senão
  `getCurrentPosition(ok, err, { enableHighAccuracy: false, timeout: 10000, maximumAge: 600000 })`;
  `err.code === err.PERMISSION_DENIED` → "Permissão de localização negada.
  Busque pelo nome da cidade."; demais códigos → "Não foi possível obter sua
  localização.". Nenhum acesso a `navigator`/`window` fora desse handler.
- Mapeamento de falhas (ADR-003): corpo é `ProblemDetail` (objeto com `status`
  numérico)? → 504: "O serviço de clima demorou para responder. Tente
  novamente."; 400: `detail`; demais (502, 500 …): "Serviço de clima
  indisponível. Tente novamente em instantes.". Sem `ProblemDetail` (status 0
  ou resposta de proxy) → "Não foi possível conectar ao servidor.".
- Template: `<main>` com container (`mx-auto max-w-page px-6 py-6 md:px-10
  md:py-12`), `h1` "Clima" (`text-heading md:text-display uppercase`),
  `CitySearch`, `geoMessage` em `text-text-muted`, região de resultado
  `<section aria-live="polite">` com `@switch (view())`.

`CitySearch` (`app-city-search`):
- `searching = input(false)`, `locating = input(false)`;
  `searchSubmitted = output<string>()`, `locateRequested = output<void>()`.
- `FormGroup` com controle `name` (`nonNullable`); `(ngSubmit)` → trim; < 2 →
  `error` "Digite ao menos 2 caracteres." sem emitir; senão emite o termo
  aparado. `type="search"`, `maxlength="100"`, `autocomplete="off"`,
  `<label for>` "Cidade", `aria-invalid="true"` + `aria-describedby` só com
  erro.
- "Buscar": `type="submit"`, `[disabled]="searching()"`,
  `[attr.aria-busy]`. "Usar minha localização": `type="button"`,
  `[disabled]="locating()"`, texto "Localizando…" enquanto `locating()`.
- Layout: `flex flex-col gap-2 md:flex-row`; input `md:flex-1`; controles
  `w-full md:w-auto` abaixo de 768px.

`CityResultList` (`app-city-result-list`): `cities = input.required<City[]>()`,
`citySelected = output<City>()`; `<ul>` com `@for (city of cities(); track city.id)`
e `<button type="button">` (linha 1 nome; linha 2 por `subtitle(city)`: município
só quando não nulo e diferente do nome, unido por " — " a `[admin1, country]`
não nulos com ", "). Botão com `group`: linha 2 em `text-caption text-text-muted`
em repouso e `group-hover:text-text` no hover, porque o hover do item usa fundo
`--color-surface-raised` e `#969696` sobre `#494949` dá 3,04:1 (< 4,5:1 exigido
por `accessibility.md`); branco sobre `#494949` dá 9:1 (auditoria 04, AUD-004).

`WeatherCard` (`app-weather-card`): `weather = input.required<Weather>()`,
`city = input<City | null>(null)`, `latitude`/`longitude` `input.required<number>()`.
`computed`: título (`city.name` ou "Sua localização"), subtítulo
(`[admin1, country]` não nulos unidos por ", ", omitindo partes nulas como na
BR-004; ou `lat.toFixed(2), lon.toFixed(2)`), temperatura, sensação e
vento com `Math.round`, horário `observedAt.slice(11, 16)` (string local, sem
`Date`, sem fuso do navegador). Exibe: ícone `weather().icon`; "23°C";
descrição; grade `grid-cols-1 md:grid-cols-3` com Sensação térmica
(`thermostat`, "24°C"), Umidade (`humidity_percentage`, "65%"), Vento (`air`,
"12 km/h NE"); "Atualizado às 14:30 (horário local)" (`text-label`); crédito
"Dados: Open-Meteo.com (CC BY 4.0)" em `text-caption text-text-muted` (peso
400 — o 700 de `text-label` é reservado a labels de indicador/horário e
botões), texto simples sem link.

`WeatherError` (`app-weather-error`): `message = input.required<string>()`,
`retryRequested = output<void>()`; `role="alert"`, borda 1px `border-danger`,
ícone `error` e título "Erro" em `text-danger`, mensagem em `text-text`,
botão ghost "Tentar novamente" (`refresh`). Sem min-height.

`WeatherSkeleton` (`app-weather-skeleton`): mesma árvore de wrappers, gaps e
paddings do `WeatherCard`; cada linha de texto vira um bloco
`bg-surface-raised` com a mesma classe `text-*` do card e conteúdo `&nbsp;`
(altura = line-height do token, nos dois breakpoints), inclusive a linha do
crédito (`text-caption`); `aria-busy="true"`, `<span class="sr-only">Carregando clima</span>`,
blocos `aria-hidden="true"`, `animate-pulse motion-reduce:animate-none`.

Acessibilidade transversal: foco pela regra base; Enter no input envia o form;
Espaço/Enter nos `<button>` nativos; ícones `aria-hidden="true"`; todo botão
com texto.

### Contrato entre camadas

| Endpoint | Sucesso | Erros (`application/problem+json`) |
|---|---|---|
| `GET /api/cities?name={texto}` | 200 `CityResponse[]` (0–5) | 400 detail "O parâmetro 'name' deve ter entre 2 e 100 caracteres."; 502 "Serviço de clima indisponível."; 504 "O serviço de clima não respondeu a tempo." |
| `GET /api/weather?latitude={lat}&longitude={lon}` | 200 `WeatherResponse` | 400 detail "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios."; 502; 504 (mesmos textos) |
| qualquer rota | — | 404/405/500 em `ProblemDetail` (classe base / catch-all) |

- Serialização: JSON com os nomes de campo de `prompt_3.md`; `admin2`,
  `admin1`, `country` podem ser `null`; `observedAt` string ISO-8601 local sem
  offset; `relativeHumidity` e `weatherCode` inteiros.
- Estados de UI por resposta: `[]` → `empty`; 1 item → `loading` → `success`;
  >1 → `choosing`; erro → `error` (mensagem por ADR-003).
- Compatibilidade: contrato inicial (ADR-001); sem versionamento de URL.

### Estratégia de impacto contratual

- **clima** — NOVO: busca de cidades (RF-001..RF-003, BR-001..BR-005, BR-016),
  clima atual por coordenadas (RF-004, BR-006..BR-010, BR-014, BR-017),
  localização (RF-005, BR-015), progresso/concorrência/falhas (RF-006, RF-007,
  BR-011..BR-013) e invariantes de integração/privacidade (RNF-001..RNF-004).
  Contratos HTTP desta seção entram como `Comportamentos novos`.
- **Efeito global do `WeatherExceptionHandler`** (decisão: manter global, como
  pedem `backend.md` "converte tudo" e `error-handling.md` "toda resposta de
  erro"): a partir desta entrega, 404/405 em qualquer rota e 500 não previsto
  passam a responder `application/problem+json` (500 com detail "Erro interno
  do servidor."). Entra no impacto `clima` como comportamento novo com cenário
  de borda (rota inexistente → 404 `ProblemDetail`); a resposta de sucesso de
  `GET /healthcheck` não muda.

### Interfaces e contratos

```typescript
// frontend/src/app/weather/weather.models.ts
export interface City {
  id: number;
  name: string;
  admin2: string | null;
  admin1: string | null;
  country: string | null;
  latitude: number;
  longitude: number;
}

export interface Weather {
  observedAt: string; // "2026-12-15T14:30" (horário local do lugar)
  temperature: number;
  apparentTemperature: number;
  relativeHumidity: number;
  windSpeed: number;
  windDirectionCardinal: 'N' | 'NE' | 'L' | 'SE' | 'S' | 'SO' | 'O' | 'NO';
  weatherCode: number;
  description: string;
  icon: string;
}
```

```java
// com.cezar.dev.airquality.weather
public record CityResponse(long id, String name, String admin2, String admin1,
    String country, double latitude, double longitude) {}

public record WeatherResponse(String observedAt, double temperature,
    double apparentTemperature, int relativeHumidity, double windSpeed,
    String windDirectionCardinal, int weatherCode, String description, String icon) {}

// OpenMeteoClient
public List<CityResponse> searchCities(String name);
public CurrentConditions fetchCurrent(double latitude, double longitude);
public record CurrentConditions(String time, double temperature,
    double apparentTemperature, int relativeHumidity, double windSpeed,
    double windDirection, int weatherCode, boolean day) {}
```

### Modelos de dados

Não se aplica: sem banco, cache ou armazenamento local. Únicos modelos são os
DTOs acima e os records JSON externos privados do `OpenMeteoClient`.

### Endpoints / comandos / jobs

- Públicos: `GET /api/cities`, `GET /api/weather` (contrato acima).
- Existente preservado: `GET /healthcheck` → `"OK"`.
- Sem jobs nem comandos.

## Integrações

- **Open-Meteo Geocoding** (`GET {geocoding-base-url}/v1/search`) e
  **Forecast** (`GET {forecast-base-url}/v1/forecast`) — API pública sem
  autenticação; JSON; rate limit não comercial < 10.000/dia, 5.000/hora,
  600/minuto (open-meteo.com/en/terms, 2026-12-18); sem SLA (aceito);
  timeouts 3s conexão / 5s leitura via `spring.http.clients.*`; sem retry e sem
  cache; 429 e demais 4xx/5xx → 502; timeout → 504; licença CC BY 4.0 (crédito
  no card). Testes: `MockRestServiceServer` via `@RestClientTest`; nenhum teste
  chama a API real.
- **Geolocation API do navegador** — exige contexto seguro (HTTPS ou
  `localhost`); opções fixas da spec; testes com `navigator.geolocation`
  substituído por stub.
- **Google Fonts** — Roboto e Material Symbols Sharp (subconjunto por
  `icon_names`); única origem externa carregada pelo navegador.
- **Proxy do `ng serve`** — encaminha `/api` ao backend só em desenvolvimento;
  com backend desligado responde `500 text/plain` vazio (verificado com Vite do
  Angular 21.2.13), tratado por ADR-003.

## Segurança, privacidade e isolamento

- Entrada: `name` limitado a 2–100 após trim; coordenadas numéricas e em faixa;
  valores do visitante vão ao upstream só como variáveis de URI codificadas
  (sem injeção na query); URLs base vêm só da configuração (sem SSRF).
- Erros: nunca expõem stack trace, mensagem de exceção ou corpo do upstream;
  exceções upstream não carregam texto do provedor.
- LGPD: coordenadas trafegam navegador → backend → Open-Meteo apenas em
  memória; nenhum log contém coordenadas ou URLs com query (exceções upstream
  não são logadas; o catch-all de 500 não recebe exceções do client, que são
  sempre traduzidas); nenhum log de requisição adicionado; níveis `DEBUG` de
  `org.springframework.web` não são habilitados. O IP do visitante não chega à
  Open-Meteo. Permissão de localização só no clique.
- Frontend: interpolação padrão do Angular (sem `innerHTML`); sem armazenamento
  local; sem CORS no backend (mesma origem via proxy).
- Sem segredos: API sem chave.
- Abuso: endpoints públicos sem rate limit podem consumir a cota da Open-Meteo;
  aceito no uso educacional (cache/rate limit fora de escopo).

## Observabilidade

- Sem métricas, tracing ou logs novos de requisição (fora de escopo; evitam
  registrar coordenadas).
- Único log novo: `ERROR` no catch-all de 500 (falha não prevista, sem dados do
  visitante).
- Diagnóstico de falhas upstream pelo status HTTP devolvido (502/504) e pela
  aba Network do navegador.

## Estratégia de testes

Convenção de rastreabilidade: cada teste ligado a cenário cita o `SCN-NNN` no
nome — JUnit `@DisplayName("SCN-0NN …")`, Vitest `it('SCN-0NN …')` (ADR-005).
Nenhum teste chama a Open-Meteo real.

### Unitários

- Backend — `WeatherServiceTest` (JUnit + Mockito, client mockado):
  validação de `name` (`null`, `""`, `"  "`, `"a"`, `" ab "` aceito e aparado,
  101 caracteres); `latitude`/`longitude` (`null`, `"abc"`, `"91"`, `"-181"`,
  `"NaN"`, limites `-90`/`90`/`-180`/`180` aceitos) com `detail` exato; tabela
  WMO completa dia/noite (parametrizado) + código desconhecido → "Condição
  desconhecida"/`cloud`; `toCardinal` (0→N, 22.4→N, 22.5→NE, 45→NE, 90→L,
  135→SE, 180→S, 225→SO, 270→O, 315→NO, 337.5→N, 360→N); mapeamento completo de
  `CurrentConditions` → `WeatherResponse`.
- Frontend — via `WeatherPanel` (Vitest + TestBed, DOM): `CitySearch` (erro
  inline com `aria-invalid`/`aria-describedby` e nenhuma requisição para `""`,
  `"   "`, `"a"`; termo aparado enviado); `CityResultList` (linha 2 com e sem
  município, partes nulas omitidas); `WeatherCard` (temperatura arredondada,
  "12 km/h NE", "Atualizado às 14:30 (horário local)", "Sua localização" +
  coordenadas com 2 casas, crédito, subtítulo sem partes nulas);
  `WeatherSkeleton` (`aria-busy`, "Carregando
  clima"); `WeatherError` (`role="alert"`).

### Integração

- `OpenMeteoClientTest` (`@RestClientTest(OpenMeteoClient.class)` +
  `MockRestServiceServer`): query params (`name` codificado, `count=10`,
  `language=pt`, `format=json`; `latitude`, `longitude`, `current`,
  `timezone=auto`); filtro `PPL*` descartando `AIRP`; limite 5 na ordem;
  `results` ausente → `[]`; só não-`PPL` → `[]`; 500 → Unavailable; 404/429 →
  Unavailable; JSON inválido → Unavailable; item `PPL` incompleto →
  Unavailable; forecast sem `current` → Unavailable; `withException(new
  SocketTimeoutException())` e `withException(new HttpTimeoutException(...))` →
  Timeout; `withException(new ConnectException())` → Unavailable.
- `WeatherControllerTest` (`@WebMvcTest` sem filtro de controller,
  `@Import(WeatherService.class)`, `@MockitoBean OpenMeteoClient`, `MockMvc`):
  200 com JSON dos contratos; 400 para `/api/cities?name=a`, `/api/cities`,
  `/api/weather?latitude=91&longitude=0`, `/api/weather?latitude=abc&longitude=0`
  com `application/problem+json`, `status`, `detail` exato e `instance`;
  client lançando Unavailable → 502 e Timeout → 504 com `detail` exato;
  rota inexistente (`/api/inexistente`) → 404 `application/problem+json`;
  `GET /healthcheck` → 200 "OK"; `OutputCaptureExtension` em `/api/weather`
  com 200, 502 e 504 sem as coordenadas enviadas no log (SCN-051, RNF-002).
- `AirqualityApplicationTests.contextLoads` continua passando (propriedades
  presentes).
- Frontend — `weather-api.spec.ts` (`HttpTestingController`): URLs relativas
  `/api/cities` e `/api/weather` e params `name`, `latitude`, `longitude`.
- Frontend — `weather-panel.spec.ts` (`HttpTestingController`): 1 resultado →
  `/api/weather` com lat/lon do candidato, sem lista; >1 → lista e nenhuma
  chamada de clima até a escolha; `[]` → mensagem vazia sem `role="alert"`;
  502 → mensagem + "Tentar novamente" repete a mesma URL/params; 504 → mensagem;
  status 0 e `500 text/plain` vazio → "Não foi possível conectar ao
  servidor."; 400 → `detail`; segunda busca antes da primeira responder →
  primeira `cancelled` e só o resultado da segunda exibido; escolha na lista
  durante uma busca pendente → busca `cancelled`, `/api/weather` da opção e
  "Buscar" reabilitado (SCN-052); geolocalização
  concedida (stub) → "Localizando…" e `/api/weather` com coordenadas; negada →
  mensagem + busca continua; sem suporte → mensagem; posição tardia após nova
  busca é ignorada e o botão de localização volta a ficar habilitado.
- `app.spec.ts`: `h1` contém "Clima" (com `provideHttpClient()` +
  `provideHttpClientTesting()`).

### E2E / BDD

- Sem runner BDD/E2E automatizado (sem dependências novas; ADR-005). `.feature`
  é a especificação; o teste que cita o `SCN` é a prova.
- `@MANUAL-ONLY` (jsdom não calcula layout; sem Playwright), verificados no QA
  (08) com navegador real:
  - 375px sem rolagem horizontal, formulário empilhado e indicadores em 1
    coluna; ≥ 768px em linha e 3 colunas; skeleton e card com mesma altura
    nos dois tamanhos.
  - Outline branco de 2px visível em todo controle via Tab e acionamento por
    Enter/Espaço.
  - Contraste AA (inclusive a linha 2 dos itens da lista no hover) e pulsação
    desligada com `prefers-reduced-motion`.
  - Aba Network: só `/api/*` + Google Fonts (apoio automatizado:
    `grep -rniE "api\.open-meteo|geocoding-api|open-meteo\.com/" frontend/src`
    sem ocorrências — o crédito "Open-Meteo.com" do card é texto, não URL).
- Cenários com dados de "Curitiba", "Reykjavik" e "São José" são automatizados
  com fixtures que espelham os payloads reais capturados em 2026-12-18 (não são
  `@MANUAL-ONLY`). A jornada real ponta a ponta (backend + Open-Meteo reais,
  backend desligado sob `ng serve`) é evidência adicional do QA (08), não
  substitui teste automatizado de `SCN`.
- Gates: `cd backend && ./mvnw test`; `cd frontend && npx ng test --watch=false`
  e `npx ng build` (com prerender); `curl localhost:8080/healthcheck` → "OK".

## Sequenciamento de implementação

1. Backend base: `application.properties`, records, exceções e
   `WeatherCondition` + mapeamentos do service (`toCardinal`) com testes
   unitários.
2. `OpenMeteoClient` com `OpenMeteoClientTest`.
3. `WeatherService` (validação) + `WeatherController` +
   `WeatherExceptionHandler` com `WeatherServiceTest` e `WeatherControllerTest`
   (inclui `/healthcheck`).
4. Shell frontend: `styles.css` (`@theme` + base), `index.html`,
   `proxy.conf.json` + `angular.json` (`serve.options.proxyConfig`),
   `provideHttpClient(withFetch())`, `app.html`/`app.ts`/`app.spec.ts`.
5. `weather.models.ts` + `WeatherApi` com `weather-api.spec.ts`.
6. Apresentacionais: `CitySearch`, `CityResultList`, `WeatherCard`,
   `WeatherError`, `WeatherSkeleton`.
7. `WeatherPanel` com `weather-panel.spec.ts`.
8. Gates completos + verificação manual (`@MANUAL-ONLY`).

Backend (1–3) e frontend (4–6) são independentes; 7 depende de 5 e 6; o
contrato entre camadas está fixado neste documento.

## Riscos e mitigação

- **Risco:** com backend desligado, o proxy do `ng serve` responde `500
  text/plain` (nunca status 0), e o critério de aceite exige "Não foi possível
  conectar ao servidor.". **Mitigação:** mapear pela presença de
  `ProblemDetail` (ADR-003) e testar status 0 e 500 sem corpo.
- **Risco:** `.material-symbols-sharp` do Google Fonts (sem camada) anula o
  tamanho de ícone dos utilitários do Tailwind. **Mitigação:** `text-icon!` /
  `text-icon-lg!`; conferência visual no QA.
- **Risco:** skeleton e card com alturas diferentes no mobile (conteúdo do card
  passa de 360px). **Mitigação:** skeleton replica a árvore e os tokens de
  texto do card com `&nbsp;`; verificação manual nos dois breakpoints.
- **Risco:** Jackson 3 (Boot 4) falhar em campos desconhecidos da Open-Meteo.
  **Mitigação:** `@JsonIgnoreProperties(ignoreUnknown = true)` nos records
  externos; teste com payload real reduzido contendo campos extras.
- **Risco:** coordenadas em notação científica na URL do Forecast.
  **Mitigação:** `BigDecimal.valueOf(v).toPlainString()`.
- **Risco:** cota da Open-Meteo esgotada por abuso dos endpoints públicos.
  **Mitigação:** aceito no uso educacional; 429 → 502 com "Tentar novamente".
- **Risco:** dados reais da Open-Meteo mudarem e alterarem exemplos dos
  critérios de aceite. **Mitigação:** testes automatizados usam fixtures; QA
  confere os exemplos reais no dia.
- **`[VIABILIDADE TÉCNICA SILENCIOSA]`:** Nenhuma pendente — o PRD não levantou
  ocorrência; o qualificador após vírgula foi confirmado na Geocoding real; a
  detecção de timeout pelo JDK `HttpClient` e a disponibilidade de
  `@RestClientTest`/`withException`/`spring.http.clients.*` foram conferidas
  nos artefatos 4.0.6/7.0.7; o comportamento do proxy foi medido.
- **`[DEPENDÊNCIA NÃO MAPEADA]`:** Nenhuma — Open-Meteo mapeada no PRD
  ("Dependências explícitas") e em "Integrações" acima.

## ADRs

- [ADR-001 — Contrato público `/api/cities` e `/api/weather` com validação
  manual no service](adrs/adr-001-contrato-api-clima.md)
- [ADR-002 — `OpenMeteoClient` com um `RestClient` e filtro de locais
  habitados no client](adrs/adr-002-fronteira-openmeteo-client.md)
- [ADR-003 — Mensagem de falha guiada pela presença de
  `ProblemDetail`](adrs/adr-003-mapeamento-falhas-frontend.md)
- [ADR-004 — Concorrência de requisições no
  `WeatherPanel`](adrs/adr-004-concorrencia-weather-panel.md)
- [ADR-005 — Rastreabilidade de `SCN` sem runner
  BDD](adrs/adr-005-rastreabilidade-scn-sem-runner-bdd.md)

## Sugestões para `sdd/contexto-projeto.md` (opcional)

- O proxy do `ng serve` (Vite, Angular 21.2) responde `500 text/plain` vazio
  quando o backend está fora; status 0 só ocorre sem o dev server.
- Spring Boot 4.0.6 / Spring Framework 7.0.7 / Jackson 3; `@RestClientTest` em
  `org.springframework.boot.restclient.test.autoconfigure`; timeouts por
  `spring.http.clients.connect-timeout`/`read-timeout`.
- O CSS do Google Fonts para ícones não usa camadas e vence utilitários do
  Tailwind 4; dimensionar ícones com o modificador `!`.
- Projeto sem runner BDD/E2E; rastreabilidade de `SCN` pelo nome dos testes.
