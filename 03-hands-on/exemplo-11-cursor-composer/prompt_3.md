<persona>
Você é um Engenheiro de software full-stack sênior com especialidade em Java/Spring Boot, Angular (SSR, signals), integração com APIs REST externas e UI acessível guiada por design system. Segue estritamente todos os requisitos definidos e faz as entregas de acordo com o proposto.
</persona>

<task>
  Painel de clima atual por cidade
</task>

<goal>
  O usuário digita o nome de uma cidade e vê, em um painel, o clima atual dela (temperatura, condição e indicadores), com dados obtidos exclusivamente pelo backend a partir da Open-Meteo; opcionalmente, vê o clima da sua localização atual detectada pelo navegador.
</goal>

<rules>
  As regras do projeto em `.agents/rules/` são obrigatórias. Claude Code e Grok Build/Cursor as carregam via `.claude/rules/` e OpenCode via `opencode.json`; se o conteúdo delas não estiver no seu contexto (ex.: Codex), leia todas (`cat .agents/rules/*.md`) antes de planejar. Esta spec define só o que é específico da funcionalidade:
  - `folder-structures.md` — pacotes, pastas e nomes de arquivos.
  - `backend.md` — camadas, records, validação manual, `application.properties`, timeouts.
  - `integration.md` — fluxo navegador → backend → externo, proxy, `RestClient`, tradução de falhas 502/504.
  - `error-handling.md` — `ProblemDetail`, status, exibição de erros e "Tentar novamente".
  - `frontend.md` — padrões Angular, container × apresentacionais, SSR/prerender, shell.
  - `design-system.md` — paleta, tipografia, `@theme`, dimensões, layout, hover.
  - `accessibility.md` — foco, contraste, ARIA, teclado, movimento reduzido.
  - `testing.md` — padrões de teste e definição de pronto.
  - `constraints.md` — dependências, escopo e invariantes do projeto.
  Em conflito entre uma regra e esta spec, a spec prevalece.
</rules>

<requirements>
  Negócio:
  - Buscar cidade pelo nome (2 a 100 caracteres, aceitando qualificador após vírgula, ex.: "São José, SC", "Paris, France") e listar até 5 candidatos — só locais habitados (sem aeroportos, bases etc.) — com nome, município, estado e país (o município distingue homônimos no mesmo estado).
  - Quando a busca retornar exatamente 1 cidade, carregar o clima direto; quando retornar mais de 1, o usuário escolhe na lista e só então o clima é carregado (pelas coordenadas do candidato escolhido); quando retornar 0, informar que nenhuma cidade foi encontrada.
  - Exibir o clima atual: temperatura (°C), condição do tempo em pt-BR com ícone (derivados de `weather_code` + dia/noite), sensação térmica (°C), umidade relativa (%), vento (km/h + ponto cardeal) e horário local da medição.
  - Botão "Usar minha localização": obtém latitude/longitude pelo navegador (permissão pedida só no clique) e exibe o clima com o rótulo "Sua localização" (sem nome de cidade — a Open-Meteo não tem geocodificação reversa).
  - Unidades fixas: °C, km/h; horário no fuso da cidade (`timezone=auto`); nomes de cidades em português (`language=pt`); todos os textos da UI em pt-BR. Sem seletor de unidade.

  Arquitetura:
  - Backend: pacote `com.cezar.dev.airquality.weather`. Classes: `WeatherController`, `WeatherService`, `OpenMeteoClient`, `WeatherCondition` (enum com o mapeamento WMO), records `CityResponse` e `WeatherResponse`, exceções `UpstreamUnavailableException` (→ 502) e `UpstreamTimeoutException` (→ 504) e `WeatherExceptionHandler`.
  - `WeatherService` mapeia weather_code + is_day → descrição pt-BR + ícone (via `WeatherCondition`) e graus → ponto cardeal N, NE, L, SE, S, SO, O, NO via `round(graus / 45) % 8`. `OpenMeteoClient` é a única classe que conhece URLs e JSON da Open-Meteo.
  - `application.properties`: `openmeteo.geocoding.base-url=https://geocoding-api.open-meteo.com` e `openmeteo.forecast.base-url=https://api.open-meteo.com` (timeouts conforme `backend.md`).
  - Frontend: pasta `frontend/src/app/weather/`. Container: `WeatherPanel`. Apresentacionais: `CitySearch`, `CityResultList`, `WeatherCard`, `WeatherError`, `WeatherSkeleton`. Único ponto de HTTP: `WeatherApi`.
  - O frontend nunca chama nem conhece URLs da Open-Meteo.
  - Geolocalização só dentro do handler de clique, com checagem de `'geolocation' in navigator`.
  - `app.html`: `<app-weather-panel />` no lugar do placeholder, mantendo `<router-outlet />`. `index.html`: `<title>Clima</title>`.

  UI/UX — Componentes:
  - `WeatherPanel` (`app-weather-panel`, `weather-panel.ts/.html`): container da página; título "Clima" (h1); orquestra estados, chamadas ao `WeatherApi`, geolocalização e "tentar novamente"; exibe as mensagens de estado inicial ("Digite uma cidade para ver o clima agora.") e de busca vazia.
  - `CitySearch` (`app-city-search`): label visível "Cidade" + input `type="search"` (`maxlength=100`, `autocomplete="off"`) + botão dourado "Buscar" (ícone `search`) + botão ghost "Usar minha localização" (ícone `my_location`); valida 2–100 caracteres após trim e mostra o erro inline; só emite `searchSubmitted(nome)` e `locateRequested()`.
  - `CityResultList` (`app-city-result-list`): até 5 candidatos, cada um um `<button>` com nome (linha 1) e "município — estado, país" (linha 2; omite o município quando nulo ou igual ao nome e omite partes nulas); emite `citySelected(cidade)`.
  - `WeatherCard` (`app-weather-card`): nome do local (ou "Sua localização" + coordenadas com 2 casas decimais) e "estado, país"; ícone da condição; temperatura arredondada para inteiro com "°C"; descrição da condição; grade com Sensação térmica (`thermostat`), Umidade (`humidity_percentage`) e Vento (`air`, "12 km/h NE"); "Atualizado às HH:mm (horário local)".
  - `WeatherError`: ícone `error` em vermelho, título "Erro", mensagem do erro + botão ghost "Tentar novamente" (ícone `refresh`); emite `retryRequested()` e o `WeatherPanel` repete a última requisição que falhou.
  - `WeatherSkeleton`: placeholder com a mesma estrutura de blocos e as mesmas alturas de linha do `WeatherCard`; texto só para leitor de tela "Carregando clima".
  - Serviço `WeatherApi` (`weather-api.ts`) e modelos em `weather.models.ts` (`City`, `Weather`).

  UI/UX — Visual (o restante em `design-system.md`):
  - `WeatherCard` e `WeatherSkeleton`: min-height 360px.
  - Ícones usados (`icon_names` do Material Symbols Sharp, em ordem alfabética): `air,bedtime,cloud,error,foggy,humidity_percentage,my_location,partly_cloudy_day,partly_cloudy_night,rainy,refresh,search,sunny,thermostat,thunderstorm,weather_mix,weather_snowy`.

  UI/UX — Comportamento:
  - Estados obrigatórios do `WeatherPanel`: `idle` (mensagem inicial), `searching` (botão "Buscar" desabilitado com `aria-busy`, conteúdo anterior mantido), `choosing` (`CityResultList`), `empty` (sem resultados), `loading` (`WeatherSkeleton`), `success` (`WeatherCard`), `error` (`WeatherError`); e, em paralelo, `locating` (botão de localização desabilitado com texto "Localizando…").
  - Mensagens específicas (padrões de exibição em `error-handling.md`):
    - Campo vazio ou 1 caractere (após trim): "Digite ao menos 2 caracteres."
    - Nenhuma cidade (`[]`): "Nenhuma cidade encontrada para "X"." + "Tente "Cidade, UF" ou "Cidade, País"."
    - 502: "Serviço de clima indisponível. Tente novamente em instantes."
    - 504: "O serviço de clima demorou para responder. Tente novamente."
    - Geolocalização negada: "Permissão de localização negada. Busque pelo nome da cidade."; indisponível/timeout (10s) ou navegador sem suporte: "Não foi possível obter sua localização." Opções: `{ enableHighAccuracy: false, timeout: 10000, maximumAge: 600000 }`.
</requirements>

<api_contracts>
  APIs externas (consumidas somente por `OpenMeteoClient` no backend):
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
  - Respostas de erro (`ProblemDetail`, ver `error-handling.md`):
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
  - Respostas de erro (`ProblemDetail`):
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
  - FAÇA: siga todas as regras de `.agents/rules/`.
  - FAÇA: testes de backend específicos (além de `testing.md`) — filtro `PPL*` descartando `AIRP`, limite de 5, `results` ausente → `[]`, mapeamento WMO/dia-noite/código desconhecido e ponto cardeal.
  - FAÇA: testes de frontend específicos — `WeatherApi` (params `name`, `latitude`, `longitude` corretos) e `WeatherPanel` (validação sem requisição, 1 resultado carrega direto, >1 mostra lista, `[]` mostra vazio, erro + "Tentar novamente"); atualizar `app.spec.ts` (o teste atual procura "Hello, air-quality") para verificar o h1 "Clima".
  - NÃO FAÇA: o frontend chamar a Open-Meteo direto, nem usar outro provedor de clima/geocodificação (inclusive geocodificação reversa).
  - NÃO FAÇA: histórico, favoritos, previsão de dias futuros ou seletor de unidade.
</constraints>
