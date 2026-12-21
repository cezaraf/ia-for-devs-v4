<persona>
Você é um Engenheiro de software full-stack sênior com especialidade em Java/Spring Boot, Angular (SSR, signals), integração com APIs REST externas e UI acessível guiada por design system. Segue estritamente todos os requisitos definidos e faz as entregas de acordo com o proposto.
</persona>

<task>
  Painel de clima atual por cidade
</task>

<goal>
  O usuário digita o nome de uma cidade e vê, em um painel, o clima atual dela (temperatura, condição e indicadores), com dados obtidos exclusivamente pelo backend a partir da Open-Meteo; opcionalmente, vê o clima da sua localização atual detectada pelo navegador.
</goal>

<requirements>
  Negócio:
  - Buscar cidade pelo nome (2 a 100 caracteres, aceitando qualificador após vírgula, ex.: "São José, SC", "Paris, France") e listar até 5 candidatos — só locais habitados (sem aeroportos, bases etc.) — com nome, município, estado e país (o município distingue homônimos no mesmo estado).
  - Quando a busca retornar exatamente 1 cidade, carregar o clima direto; quando retornar mais de 1, o usuário escolhe na lista e só então o clima é carregado (pelas coordenadas do candidato escolhido); quando retornar 0, informar que nenhuma cidade foi encontrada.
  - Exibir o clima atual: temperatura (°C), condição do tempo em pt-BR com ícone (derivados de `weather_code` + dia/noite), sensação térmica (°C), umidade relativa (%), vento (km/h + ponto cardeal) e horário local da medição.
  - Botão "Usar minha localização": obtém latitude/longitude pelo navegador (permissão pedida só no clique) e exibe o clima com o rótulo "Sua localização" (sem nome de cidade — a Open-Meteo não tem geocodificação reversa).
  - Unidades fixas: °C, km/h; horário no fuso da cidade (`timezone=auto`); nomes de cidades em português (`language=pt`); todos os textos da UI em pt-BR. Sem seletor de unidade.

  Arquitetura:
  - Backend: tudo da funcionalidade no pacote `com.cezar.dev.airquality.weather` (projeto `backend`, Spring Boot 4.0.6, Java 25). Classes: `WeatherController`, `WeatherService`, `OpenMeteoClient`, `WeatherCondition` (enum com o mapeamento WMO), records `CityResponse` e `WeatherResponse`, exceções `UpstreamUnavailableException` (→ 502) e `UpstreamTimeoutException` (→ 504) e `WeatherExceptionHandler`. Não renomear o pacote base `airquality` nem mover o `HealthCheckController`.
  - Responsabilidades no backend: `WeatherController` só recebe parâmetros e delega; `WeatherService` valida entrada, orquestra e mapeia (weather_code + is_day → descrição pt-BR + ícone; graus → ponto cardeal N, NE, L, SE, S, SO, O, NO via `round(graus / 45) % 8`); `OpenMeteoClient` é a única classe que conhece URLs e JSON da Open-Meteo e traduz falhas upstream em `UpstreamUnavailableException`/`UpstreamTimeoutException`; `WeatherExceptionHandler` (`@RestControllerAdvice` estendendo `ResponseEntityExceptionHandler`) converte tudo em `ProblemDetail`.
  - Configuração em `application.properties`: URLs em chaves próprias `openmeteo.geocoding.base-url=https://geocoding-api.open-meteo.com` e `openmeteo.forecast.base-url=https://api.open-meteo.com`; timeouts pelas propriedades nativas do Spring Boot 4 `spring.http.clients.connect-timeout=3s` e `spring.http.clients.read-timeout=5s` (aplicadas ao `RestClient.Builder` auto-configurado; o cliente detectado neste classpath é o JDK `HttpClient`).
  - Frontend: tudo da funcionalidade em `frontend/src/app/weather/` (Angular 21, standalone, signals). `WeatherPanel` é o único componente que chama `WeatherApi` e guarda o estado; `CitySearch`, `CityResultList`, `WeatherCard`, `WeatherError` e `WeatherSkeleton` são apresentacionais (só `input()`/`output()`, sem HTTP). `WeatherApi` (service) é o único ponto de HTTP, sempre em URL relativa `/api/...`.
  - Integração: `proxy.conf.json` na raiz do frontend mapeando `/api` → `http://localhost:8080`, referenciado em `angular.json` (`serve.options.proxyConfig`); `provideHttpClient(withFetch())` em `app.config.ts`. Sem CORS no backend.
  - Fluxo de dados obrigatório: navegador → backend (`/api/*`) → Open-Meteo. O frontend nunca chama nem conhece URLs da Open-Meteo.
  - SSR/prerender (rota `**` em `RenderMode.Prerender`): nenhum acesso a `window`/`navigator` na inicialização de componentes/serviços; geolocalização só dentro do handler de clique (que só existe no navegador) e com checagem de `'geolocation' in navigator`. Nenhuma chamada HTTP durante a renderização inicial.
  - `app.html`: substituir somente o bloco placeholder do Angular por `<app-weather-panel />`, mantendo `<router-outlet />`. `index.html`: `lang="pt-BR"`, `<title>Clima</title>` e os links de fonte/ícones listados em Tipografia.

  UI/UX — Componentes:
  - `WeatherPanel` (`app-weather-panel`, `weather-panel.ts/.html`): container da página; título "Clima" (h1); orquestra estados, chamadas ao `WeatherApi`, geolocalização e "tentar novamente"; exibe as mensagens de estado inicial ("Digite uma cidade para ver o clima agora.") e de busca vazia.
  - `CitySearch` (`app-city-search`): label visível "Cidade" + input `type="search"` (`maxlength=100`, `autocomplete="off"`) + botão dourado "Buscar" (ícone `search`) + botão ghost "Usar minha localização" (ícone `my_location`); valida 2–100 caracteres após trim e mostra o erro inline; só emite `searchSubmitted(nome)` e `locateRequested()` (nunca nomes de eventos nativos do DOM, como `search`).
  - `CityResultList` (`app-city-result-list`): até 5 candidatos, cada um um `<button>` com nome (linha 1) e "município — estado, país" (linha 2; omite o município quando nulo ou igual ao nome e omite partes nulas); emite `citySelected(cidade)`.
  - `WeatherCard` (`app-weather-card`): nome do local (ou "Sua localização" + coordenadas com 2 casas decimais) e "estado, país"; ícone da condição; temperatura arredondada para inteiro com "°C"; descrição da condição; grade com Sensação térmica (`thermostat`), Umidade (`humidity_percentage`) e Vento (`air`, "12 km/h NE"); "Atualizado às HH:mm (horário local)".
  - `WeatherError`: ícone `error` em vermelho, título "Erro", mensagem do erro + botão ghost "Tentar novamente" (ícone `refresh`); emite `retryRequested()` e o `WeatherPanel` repete a última requisição que falhou.
  - `WeatherSkeleton`: placeholder com a mesma estrutura de blocos e as mesmas alturas de linha do `WeatherCard` (mesma altura final em ambos os breakpoints), blocos na cor `--color-surface-raised` com pulsação de opacidade.
  - Serviço `WeatherApi` (`weather-api.ts`) e modelos em `weather.models.ts` (`City`, `Weather`).
  - Arquivos sem sufixo `.component`/`.service`, no padrão do `app.ts` existente.
  - Use nos arquivos gerados os nomes exatos definidos aqui.

  UI/UX — Paleta de cores (defina como CSS variables/design tokens do projeto):
  - Tema único escuro (DESIGN.md): fundo `#000000`, superfície `#202020`, superfície elevada/hover/skeleton `#494949`, texto `#FFFFFF`, texto secundário `#969696`, borda de input `#7D7D7D`, borda ghost `rgba(255,255,255,0.5)`, acento `#FFC000`, acento hover `#917300`, texto sobre acento `#000000`, erro `#FF5A4E`, foco `#FFFFFF`.
  - Tokens: `--color-bg`, `--color-surface`, `--color-surface-raised`, `--color-text`, `--color-text-muted`, `--color-border`, `--color-border-ghost`, `--color-accent`, `--color-accent-hover`, `--color-on-accent`, `--color-danger`, `--color-focus`.
  - Acento dourado só no fundo do botão "Buscar"; nunca em texto, ícone, temperatura, borda ou decoração.
  - Vermelho só no ícone `error`, no título "Erro" e na borda de 1px do `WeatherError`; nunca em botões nem em texto corrido.
  - Texto secundário sempre `#969696` (Ash `#7D7D7D` do DESIGN.md não é usado em texto: falha AA sobre `#202020`).

  UI/UX — Tipografia:
  - Roboto 400 (Google Fonts, fallback `'Helvetica Neue', Arial, sans-serif`): títulos, temperatura, valores e corpo — peso 400 domina.
  - Roboto 700: só labels de indicador/horário (12px) e texto dos botões.
  - Maior destaque: temperatura em `clamp(3.375rem, 2rem + 8vw, 7.5rem)` (54→120px), peso 400, line-height 0.92.
  - Caixa alta via CSS (`uppercase`) em título, nome do local, condição, labels e botões; o texto no DOM fica em caixa normal (leitores de tela). Sem itálico.
  - Ícones: Material Symbols Sharp (peso 400, FILL 0, GRAD 0, opsz 24), classe `material-symbols-sharp`.
  - Links no `index.html`: preconnect para `https://fonts.googleapis.com` e `https://fonts.gstatic.com` (crossorigin); `https://fonts.googleapis.com/css2?family=Roboto:wght@400;700&display=swap`; `https://fonts.googleapis.com/css2?family=Material+Symbols+Sharp:opsz,wght,FILL,GRAD@24,400,0,0&icon_names=air,bedtime,cloud,error,foggy,humidity_percentage,my_location,partly_cloudy_day,partly_cloudy_night,rainy,refresh,search,sunny,thermostat,thunderstorm,weather_mix,weather_snowy&display=block` (nomes em ordem alfabética).

  UI/UX — Dimensões e layout (únicos valores permitidos — não inventar fora desta lista):
  - Container: max-width 1200px centrado; padding lateral 40px (≥768px) / 24px (<768px); padding vertical 48px (≥768px) / 24px (<768px).
  - Escala de espaçamento: 4, 8, 16, 24, 32, 40, 48, 56px (Tailwind `--spacing: 4px` → só `1, 2, 4, 6, 8, 10, 12, 14`).
  - Input e botões: altura 56px; input padding horizontal 16px, fundo `--color-bg`, borda 1px `--color-border`; "Buscar" padding horizontal 24px; ghost padding horizontal 16px, borda 1px `--color-border-ghost`, texto 100% branco.
  - `WeatherCard`/`WeatherSkeleton`/`WeatherError`: fundo `--color-surface`, padding 40px (≥768px) / 24px (<768px), min-height 360px (`WeatherError` sem min-height).
  - Itens da `CityResultList`: min-height 56px, padding 16px, fundo `--color-surface`, gap 8px entre itens.
  - Arredondamentos: `--radius-card: 0`, `--radius-control: 0` (nada arredondado).
  - Sombra: nenhuma (profundidade só por camada de cor `#000` → `#202020` → `#494949`).
  - Tamanhos de texto: temperatura `clamp(3.375rem, 2rem + 8vw, 7.5rem)`/lh 0.92; título "Clima" 40px/lh 1.15 (≥768px) e 27px/lh 1.37 (<768px); nome do local 27px/lh 1.37; condição 18px/lh 1.56; valor de indicador 24px/lh 1.2; corpo, input e botões 16px/lh 1.5; "estado, país" 14px/lh 1.5; label de indicador e horário 12px/lh 1.83, peso 700, letter-spacing 0.06rem (0.96px); ícone da condição 48px; demais ícones 24px.
  - Breakpoint único 768px: abaixo dele formulário empilhado (input e botões 100% de largura, gap 8px) e indicadores em 1 coluna; a partir dele formulário em linha (input flex 1, gap 8px) e indicadores em 3 colunas.

  UI/UX — Repetibilidade (geração determinística):
  - Use exatamente os valores definidos nesta spec; não inventar cor, tamanho, sombra ou fonte fora dos tokens.
  - Expor todos os tokens (cor, raio, sombra, fonte) como variáveis — nunca hardcoded dentro dos componentes.
  - Tokens declarados uma única vez em `src/styles.css` via `@theme` do Tailwind 4, zerando os padrões (`--color-*: initial`, `--font-*: initial`, `--text-*: initial`, `--radius-*: initial`, `--shadow-*: initial`, `--breakpoint-*: initial`) e definindo só os desta spec: cores da Paleta; `--font-sans: 'Roboto', 'Helvetica Neue', Arial, sans-serif`; `--font-weight-normal: 400`; `--font-weight-bold: 700`; `--breakpoint-md: 48rem`; `--container-page: 75rem`; `--spacing: 4px`; `--radius-card: 0`; `--radius-control: 0`; e um token por tamanho de texto, cada um com seu `--line-height`: `--text-temp: clamp(3.375rem, 2rem + 8vw, 7.5rem)` (lh 0.92), `--text-display: 2.5rem` (lh 1.15, título ≥768px), `--text-heading: 1.6875rem` (lh 1.37, título <768px e nome do local), `--text-condition: 1.125rem` (lh 1.56), `--text-metric: 1.5rem` (lh 1.2), `--text-body: 1rem` (lh 1.5), `--text-caption: 0.875rem` (lh 1.5), `--text-label: 0.75rem` (lh 1.83, `--text-label--letter-spacing: 0.06rem`, `--text-label--font-weight: 700`), `--text-icon: 1.5rem` (lh 1), `--text-icon-lg: 3rem` (lh 1). Componentes usam só utilitários desses tokens — proibido valor arbitrário (`text-[13px]`, `bg-[#123]`).
  - Nenhuma biblioteca de UI, ícones ou fontes além das explicitamente listadas aqui.

  UI/UX — Comportamento:
  - Estados obrigatórios do `WeatherPanel`: `idle` (mensagem inicial), `searching` (botão "Buscar" desabilitado com `aria-busy`, conteúdo anterior mantido), `choosing` (`CityResultList`), `empty` (sem resultados), `loading` (`WeatherSkeleton`), `success` (`WeatherCard`), `error` (`WeatherError`); e, em paralelo, `locating` (botão de localização desabilitado com texto "Localizando…").
  - Uma nova busca/seleção cancela a requisição anterior; resposta antiga nunca sobrescreve a mais nova.
  - Erros exibidos ao usuário:
    - Campo vazio ou 1 caractere (após trim): "Digite ao menos 2 caracteres." inline abaixo do input (`aria-describedby`, `aria-invalid="true"`), sem requisição.
    - Nenhuma cidade (`[]`): "Nenhuma cidade encontrada para "X"." + "Tente "Cidade, UF" ou "Cidade, País"." — texto neutro, sem `WeatherError`.
    - 502: "Serviço de clima indisponível. Tente novamente em instantes." + "Tentar novamente".
    - 504: "O serviço de clima demorou para responder. Tente novamente." + "Tentar novamente".
    - Backend inacessível (status 0): "Não foi possível conectar ao servidor." + "Tentar novamente".
    - 400 inesperado: exibe o `detail` do ProblemDetail + "Tentar novamente".
    - Geolocalização negada: "Permissão de localização negada. Busque pelo nome da cidade." inline (texto secundário), sem `WeatherError`; indisponível/timeout (10s): "Não foi possível obter sua localização." inline. Navegador sem suporte: mesma mensagem de indisponível. Opções: `{ enableHighAccuracy: false, timeout: 10000, maximumAge: 600000 }`.
  - Acessibilidade: foco visível em todo interativo (outline 2px sólido `--color-focus`, offset 2px; nunca `outline: none` sem substituto); contraste mínimo WCAG AA (4,5:1 texto, 3:1 bordas de controle); alvos de toque ≥ 48px (todos têm 56px); região de resultado com `aria-live="polite"`; `WeatherError` com `role="alert"`; `WeatherSkeleton` com `aria-busy="true"` e texto só para leitor de tela "Carregando clima"; ícones decorativos com `aria-hidden="true"` (todo botão tem texto); Enter no input envia a busca; `prefers-reduced-motion: reduce` desliga a pulsação do skeleton; interações só por cor (sem scale/translate).
  - Hover: "Buscar" `#FFC000` → `#917300`; ghost → fundo `--color-surface` + borda 100% branca; item da lista → `--color-surface-raised`.
</requirements>

<api_contracts>
  APIs externas (consumidas somente por `OpenMeteoClient` no backend; URLs montadas com `UriBuilder`/`queryParam`, nunca por concatenação):
  - Open-Meteo Geocoding: `GET https://geocoding-api.open-meteo.com/v1/search?name={nome}&count=10&language=pt&format=json` — converte nome em candidatos (busca por prefixo); usa `results[].id, name, feature_code, admin2, admin1, country, latitude, longitude`; mantém só `feature_code` iniciando em `PPL` (locais habitados) e devolve os 5 primeiros na ordem da API; `results` ausente ou vazio (ou nenhum `PPL*`) = nenhuma cidade.
  - Open-Meteo Forecast: `GET https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,wind_direction_10m,weather_code,is_day&timezone=auto` — clima atual (padrões: °C, km/h); usa o objeto `current` (`time` em ISO-8601 local sem offset).

  APIs de backend:
  - `GET /api/cities?name={texto}`: busca candidatos. `name` obrigatório; após trim, 2 a 100 caracteres.
  - Resposta de sucesso (200): array JSON (0 a 5 itens) de objetos:
    - `id`: number (inteiro longo, id do Geocoding)
    - `name`: string
    - `admin2`: string | null (município)
    - `admin1`: string | null (estado/província)
    - `country`: string | null
    - `latitude`: number
    - `longitude`: number
    - Exemplo (dados reais de "São José"): `[{ "id": 3448744, "name": "São José", "admin2": "São José", "admin1": "Santa Catarina", "country": "Brasil", "latitude": -27.61528, "longitude": -48.6275 }, { "id": 3448742, "name": "São José", "admin2": "Braço do Norte", "admin1": "Santa Catarina", "country": "Brasil", "latitude": -28.21344, "longitude": -49.16383 }]`
  - Respostas de erro (`application/problem+json`, campos `type`, `title`, `status`, `detail`, `instance`; `detail` em pt-BR, sem stack trace nem corpo da Open-Meteo):
    - 400: `name` ausente, vazio ou com menos de 2 / mais de 100 caracteres após trim — detail "O parâmetro 'name' deve ter entre 2 e 100 caracteres."
    - 502: Geocoding respondeu 4xx/5xx, falhou a conexão ou devolveu JSON inválido — detail "Serviço de clima indisponível."
    - 504: timeout de conexão (3s) ou leitura (5s) no Geocoding — detail "O serviço de clima não respondeu a tempo."
  - `GET /api/weather?latitude={lat}&longitude={lon}`: clima atual por coordenadas (usado após escolher a cidade e pela geolocalização). Ambos obrigatórios; `latitude` ∈ [-90, 90], `longitude` ∈ [-180, 180].
  - Resposta de sucesso (200): objeto JSON:
    - `observedAt`: string (ISO-8601 local sem offset, ex. `"2026-12-15T14:30"`, vindo de `current.time`)
    - `temperature`: number (°C, como recebido)
    - `apparentTemperature`: number (°C)
    - `relativeHumidity`: number (inteiro, %)
    - `windSpeed`: number (km/h)
    - `windDirectionCardinal`: string (`N`, `NE`, `L`, `SE`, `S`, `SO`, `O` ou `NO`)
    - `weatherCode`: number (inteiro, código WMO)
    - `description`: string (pt-BR)
    - `icon`: string (nome do Material Symbol)
    - Exemplo: `{ "observedAt": "2026-12-15T14:30", "temperature": 23.4, "apparentTemperature": 24.1, "relativeHumidity": 65, "windSpeed": 11.9, "windDirectionCardinal": "NE", "weatherCode": 61, "description": "Chuva fraca", "icon": "rainy" }`
  - Mapeamento `WeatherCondition` (código → descrição | ícone dia / noite): 0 Céu limpo | `sunny` / `bedtime`; 1 Predominantemente limpo e 2 Parcialmente nublado | `partly_cloudy_day` / `partly_cloudy_night`; 3 Nublado | `cloud`; 45 Nevoeiro, 48 Nevoeiro com geada | `foggy`; 51 Garoa fraca, 53 Garoa moderada, 55 Garoa intensa | `rainy`; 56 Garoa congelante fraca, 57 Garoa congelante intensa | `weather_mix`; 61 Chuva fraca, 63 Chuva moderada, 65 Chuva forte | `rainy`; 66 Chuva congelante fraca, 67 Chuva congelante forte | `weather_mix`; 71 Neve fraca, 73 Neve moderada, 75 Neve forte, 77 Grãos de neve | `weather_snowy`; 80 Pancadas de chuva fracas, 81 Pancadas de chuva moderadas, 82 Pancadas de chuva violentas | `rainy`; 85 Pancadas de neve fracas, 86 Pancadas de neve fortes | `weather_snowy`; 95 Trovoada, 96 Trovoada com granizo fraco, 99 Trovoada com granizo forte | `thunderstorm`; código desconhecido → "Condição desconhecida" | `cloud`.
  - Respostas de erro (mesmo formato ProblemDetail):
    - 400: `latitude`/`longitude` ausente, não numérico ou fora do intervalo — detail "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios."
    - 502: Forecast respondeu 4xx/5xx, falhou a conexão ou devolveu JSON inválido/sem `current` — detail "Serviço de clima indisponível."
    - 504: timeout de conexão (3s) ou leitura (5s) no Forecast — detail "O serviço de clima não respondeu a tempo."
</api_contracts>

<acceptance_criteria>
  Cubra pelo menos: caminho feliz, um erro de entrada/validação, uma falha externa (rede/serviço) e um caso ambíguo ou de borda.
  - Dado backend e Open-Meteo disponíveis, quando digito "Curitiba", clico "Buscar" (ou pressiono Enter) e escolho na lista o item "Curitiba" / "Paraná, Brasil", então vejo o `WeatherSkeleton` e em seguida o `WeatherCard` com "CURITIBA", "PARANÁ, BRASIL", temperatura inteira em °C, condição com ícone, sensação térmica, umidade, vento em km/h com ponto cardeal e "Atualizado às HH:mm (horário local)".
  - Dado que a busca retorna exatamente 1 cidade após o filtro (ex.: "Reykjavik" → "Reiquiavique"; o aeroporto é descartado), quando busco, então o clima carrega direto, sem `CityResultList`.
  - Dado que "São José" retorna homônimos no mesmo estado, quando busco, então vejo a `CityResultList` com até 5 opções distinguíveis ("Santa Catarina, Brasil" e "Braço do Norte — Santa Catarina, Brasil"), sem aeroportos, e nenhuma chamada a `/api/weather` acontece até eu escolher; ao escolher, o clima é carregado com a latitude/longitude daquela opção.
  - Dado o campo vazio, só com espaços ou com 1 caractere, quando clico "Buscar", então nenhuma requisição é feita e vejo "Digite ao menos 2 caracteres." associada ao input.
  - Dado `GET /api/cities?name=a`, `GET /api/cities` sem `name`, `GET /api/weather?latitude=91&longitude=0` ou `GET /api/weather?latitude=abc&longitude=0`, quando chamados, então o backend responde 400 em `application/problem+json` com o `detail` definido.
  - Dado que a busca "Xyzwq" retorna `[]`, quando busco, então vejo "Nenhuma cidade encontrada para "Xyzwq"." com a dica de qualificador, sem painel de erro vermelho.
  - Dado que a Open-Meteo responde 5xx (ou JSON inválido), quando busco cidade ou carrego o clima, então o backend responde 502 e a UI mostra o `WeatherError` "Serviço de clima indisponível. Tente novamente em instantes."; ao clicar "Tentar novamente", a mesma requisição é repetida.
  - Dado que a Open-Meteo não responde dentro do read timeout de 5s, quando consulto, então o backend responde 504 e a UI mostra "O serviço de clima demorou para responder. Tente novamente." com "Tentar novamente".
  - Dado o backend desligado, quando busco, então a UI mostra "Não foi possível conectar ao servidor." com "Tentar novamente".
  - Dado a permissão de localização concedida, quando clico "Usar minha localização", então o botão mostra "Localizando…", o clima é carregado via `/api/weather?latitude=…&longitude=…` e o `WeatherCard` exibe "SUA LOCALIZAÇÃO" com as coordenadas (2 casas).
  - Dado a permissão negada, quando clico "Usar minha localização", então vejo "Permissão de localização negada. Busque pelo nome da cidade." e a busca manual continua funcionando.
  - Dado que disparo uma busca e, antes de responder, disparo outra, quando ambas retornam, então só o resultado da última aparece.
  - Dado um `weather_code` fora da tabela, quando o clima é carregado, então `description` = "Condição desconhecida" e `icon` = `cloud`.
  - Dado a aba Network do navegador, quando uso o painel, então só existem requisições para `/api/*` (nenhuma para `open-meteo.com`), além das fontes do Google Fonts.
  - Dado viewport de 375px, quando abro o painel, então não há rolagem horizontal, o formulário está empilhado e os indicadores em 1 coluna; a partir de 768px, formulário em linha e indicadores em 3 colunas; `WeatherSkeleton` e `WeatherCard` têm a mesma altura em ambos.
  - Dado navegação só por teclado, quando percorro com Tab, então todo controle mostra o outline branco de 2px e é acionável por Enter/Espaço.
  - Dado as mudanças, quando executo `./mvnw test`, `npx ng test --watch=false` e `npx ng build`, então tudo passa (inclusive o prerender) e `GET /healthcheck` continua respondendo "OK".
</acceptance_criteria>

<constraints>
  - FAÇA: chamadas à Open-Meteo com `RestClient` (`spring-boot-starter-restclient`, já no `pom.xml`) a partir do `RestClient.Builder` injetado (timeouts via `spring.http.clients.*`). Timeout → `UpstreamTimeoutException` (504): percorrer a cadeia de causas da `ResourceAccessException` e casar `java.net.SocketTimeoutException` ou `java.net.http.HttpTimeoutException` (o cliente JDK lança esta, inclusive `HttpConnectTimeoutException`); demais falhas → `UpstreamUnavailableException` (502). Teste os dois tipos de timeout. Sem retry.
  - FAÇA: DTOs como `record`; validação de parâmetros manual no `WeatherService` (sem adicionar `spring-boot-starter-validation`).
  - FAÇA: testes de backend — `OpenMeteoClient`/`WeatherService` com `MockRestServiceServer` (sucesso, filtro `PPL*` descartando `AIRP`, limite de 5, `results` ausente → `[]`, 5xx → 502, JSON inválido → 502, timeout → 504, mapeamento WMO/dia-noite/código desconhecido, ponto cardeal) e `WeatherController` com `MockMvc` (200, 400s, 502, 504 em ProblemDetail). Nenhum teste chama a Open-Meteo real.
  - FAÇA: testes de frontend com Vitest — `WeatherApi` com `HttpTestingController` (params `name`, `latitude`, `longitude` corretos) e `WeatherPanel` (validação sem requisição, 1 resultado carrega direto, >1 mostra lista, `[]` mostra vazio, erro + "Tentar novamente"); atualizar `app.spec.ts` (o teste atual procura "Hello, air-quality") para verificar o h1 "Clima".
  - FAÇA: siga os padrões existentes do frontend — componentes standalone, `ChangeDetectionStrategy.OnPush`, `signal`/`computed`, `input()`/`output()`, `inject()`, control flow `@if`/`@for` (com `track city.id`), Reactive Forms de `@angular/forms` no `CitySearch`, arquivos sem sufixo como `app.ts`, Prettier do projeto (`singleQuote`, `printWidth: 100`).
  - NÃO FAÇA: o frontend chamar a Open-Meteo direto, nem usar outro provedor de clima/geocodificação (inclusive geocodificação reversa).
  - NÃO FAÇA: cache, banco, autenticação, histórico, favoritos, previsão de dias futuros, seletor de unidade, i18n, novas rotas, retry automático, configuração CORS ou proxy no `server.ts` (o proxy vale só para `ng serve`).
  - NÃO FAÇA: adicionar dependências Maven ou npm (inclusive Angular Material, bibliotecas de ícones ou `@fontsource`); fonte e ícones só pelos links do Google Fonts listados.
  - NUNCA: quebrar `GET /healthcheck` nem renomear o pacote `com.cezar.dev.airquality` / projeto `air-quality`.
  - NUNCA: expor stack trace, mensagem de exceção ou corpo da Open-Meteo nas respostas de erro.
  - NUNCA: acessar `window`/`navigator` fora do navegador (quebra o prerender) nem usar cor, tamanho, fonte, sombra ou raio fora dos tokens desta spec.
</constraints>
