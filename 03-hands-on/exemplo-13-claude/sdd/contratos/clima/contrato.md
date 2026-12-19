# Contrato vivo — Clima

## Propósito

Painel de clima atual: busca de cidades habitadas, clima por coordenadas ou localização do navegador, via backend que consulta a Open-Meteo, com erros padronizados.

## Comportamentos

### Comportamento: Busca de cidades habitadas

O sistema deve responder `GET /api/cities?name={texto}` com 200 e um array JSON
de 0 a 5 cidades (`id`, `name`, `admin2`, `admin1`, `country`, `latitude`,
`longitude`), obtidas da Open-Meteo Geocoding com `count=10` e `language=pt`,
mantendo só locais habitados (`feature_code` iniciado em `PPL`) na ordem do
provedor; o termo aparado é repassado sem interpretação do qualificador após
vírgula.

#### Cenário: Aeroporto descartado (SCN-001)

- DADO que a Geocoding devolve para "Reykjavik" um local `PPLC` e um `AIRP`
- QUANDO o backend busca cidades por "Reykjavik"
- ENTÃO a lista tem 1 cidade, "Reiquiavique"

#### Cenário: Limite de 5 cidades (SCN-002)

- DADO que a Geocoding devolve 7 locais `PPL`
- QUANDO o backend busca cidades
- ENTÃO a lista tem os 5 primeiros, na ordem do provedor

#### Cenário: Nenhum local habitado (SCN-003)

- DADO que a Geocoding devolve resposta sem `results` ou só com `AIRP`
- QUANDO o backend busca cidades
- ENTÃO a lista é vazia (`[]`)

#### Cenário: Busca pela API (SCN-012, SCN-015)

- DADO que o provedor devolve duas cidades "São José"
- QUANDO o cliente chama `GET /api/cities?name=São José` (com ou sem espaços nas extremidades)
- ENTÃO a resposta é 200 com 2 objetos no formato do contrato e o provedor recebe o termo aparado

### Comportamento: Validação de parâmetros da API de clima

O sistema deve rejeitar com 400 `application/problem+json`, sem consultar o
provedor: `name` ausente ou fora de 2–100 caracteres após trim (detail "O
parâmetro 'name' deve ter entre 2 e 100 caracteres."); `latitude`/`longitude`
ausente, não numérico (sem sufixos como `10d`, hexadecimal ou mais de 32 caracteres) ou fora de [-90, 90] / [-180, 180] (detail "Os
parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são
obrigatórios.").

#### Cenário: Nome inválido (SCN-014)

- DADO o backend em execução
- QUANDO o cliente chama `GET /api/cities?name=a` ou `GET /api/cities`
- ENTÃO a resposta é 400 `application/problem+json` com o detail do nome

#### Cenário: Coordenadas inválidas (SCN-016)

- DADO o backend em execução
- QUANDO o cliente chama `GET /api/weather?latitude=91&longitude=0` ou `GET /api/weather?latitude=abc&longitude=0`
- ENTÃO a resposta é 400 `application/problem+json` com o detail das coordenadas

#### Cenário: Parâmetros válidos nos limites são aceitos (SCN-013, SCN-015)

- DADO o backend em execução e o provedor disponível
- QUANDO o cliente chama `GET /api/weather?latitude=90&longitude=180` ou `GET /api/cities?name=%20ab%20`
- ENTÃO a resposta é 200 e o provedor é consultado (com o termo aparado "ab", no caso do nome)

### Comportamento: Clima atual por coordenadas

O sistema deve responder `GET /api/weather?latitude={lat}&longitude={lon}` com
200 e `observedAt` (horário local de `current.time`, sem offset),
`temperature`, `apparentTemperature`, `relativeHumidity`, `windSpeed`,
`windDirectionCardinal` (N, NE, L, SE, S, SO, O, NO por `round(graus/45) % 8`),
`weatherCode`, `description` e `icon` (tabela WMO dia/noite da BR-007),
consultando a Open-Meteo Forecast com `timezone=auto`.

#### Cenário: Clima mapeado (SCN-011, SCN-013)

- DADO que a Forecast devolve código 61, dia, vento de 45°
- QUANDO o cliente chama `GET /api/weather` com coordenadas válidas (inclusive os limites ±90/±180)
- ENTÃO a resposta é 200 com `description` "Chuva fraca", `icon` "rainy" e `windDirectionCardinal` "NE"

#### Cenário: Código desconhecido (SCN-009)

- DADO que a Forecast devolve um código fora da tabela WMO
- QUANDO o clima é mapeado
- ENTÃO `description` é "Condição desconhecida" e `icon` é "cloud"

#### Cenário: Limites do ponto cardeal (SCN-010)

- DADO direções de vento de 337,5° e 360°
- QUANDO o clima é mapeado
- ENTÃO o ponto cardeal é "N"

### Comportamento: Falhas do provedor e erros padronizados

O sistema deve responder 502 (detail "Serviço de clima indisponível.") quando
a Open-Meteo responder 4xx/5xx, recusar a conexão ou devolver JSON inválido ou
incompleto, e 504 (detail "O serviço de clima não respondeu a tempo.") em
timeout de conexão (3s) ou leitura (5s), sem expor detalhes internos (direção do vento fora de 0–360 vinda do provedor também é 502) e sem
registrar as coordenadas do visitante em log (RNF-002); toda
resposta de erro de qualquer rota (inclusive 404/405 e 500 não previsto, com
detail "Erro interno do servidor.") é `application/problem+json`; os 4xx da
infraestrutura (exceto 400) têm detail fixo em pt-BR (ex.: 404 "Recurso não
encontrado.", 405 "Método não permitido."); a resposta
de sucesso de `GET /healthcheck` não muda.

#### Cenário: Provedor indisponível (SCN-006, SCN-017)

- DADO que a Open-Meteo responde 500
- QUANDO o cliente chama `/api/cities` ou `/api/weather`
- ENTÃO a resposta é 502 `application/problem+json` com o detail de indisponibilidade

#### Cenário: Provedor sem resposta a tempo (SCN-007, SCN-018)

- DADO que a chamada à Open-Meteo estoura o timeout
- QUANDO o cliente chama `/api/cities` ou `/api/weather`
- ENTÃO a resposta é 504 `application/problem+json` com o detail de timeout

#### Cenário: Rota inexistente (SCN-019)

- DADO o backend em execução
- QUANDO o cliente chama `GET /api/inexistente`
- ENTÃO a resposta é 404 `application/problem+json`

#### Cenário: Healthcheck preservado (SCN-020)

- DADO o backend em execução
- QUANDO o cliente chama `GET /healthcheck`
- ENTÃO a resposta é 200 com corpo "OK"

#### Cenário: Coordenadas fora do log (SCN-051)

- DADO que o provedor responde normalmente, está indisponível ou estoura o timeout
- QUANDO o cliente chama `GET /api/weather?latitude=-27.6153&longitude=-48.6318`
- ENTÃO a resposta é 200, 502 ou 504 e o log da aplicação não contém as coordenadas enviadas

### Comportamento: Painel inicial e cliente da API

O sistema deve abrir o painel com título "Clima" (h1, `<title>Clima</title>`),
mensagem "Digite uma cidade para ver o clima agora." e nenhuma requisição;
consultar o backend só por URLs relativas `/api/cities` e `/api/weather`;
nunca chamar a Open-Meteo pelo navegador; exibir foco visível e contraste AA
conforme o design system.

#### Cenário: Painel inicial (SCN-021)

- DADO o painel recém-carregado
- QUANDO a página inicial é renderizada
- ENTÃO o h1 é "Clima", a mensagem inicial aparece e nenhuma requisição HTTP é feita

#### Cenário: Cliente usa URLs relativas (SCN-022, SCN-023)

- DADO o serviço de API do frontend
- QUANDO busca cidades ou clima
- ENTÃO as requisições vão para `/api/cities?name=…` e `/api/weather?latitude=…&longitude=…`

#### Cenário: Só o backend e o Google Fonts no navegador (SCN-024, manual)

- DADO o painel em uso no navegador
- QUANDO o Visitante do painel busca, escolhe e usa a localização
- ENTÃO a aba Network só mostra `/api/*` e o Google Fonts

### Comportamento: Busca e escolha de cidade no painel

O sistema deve validar o termo (trim, ≥ 2 caracteres) com mensagem inline
"Digite ao menos 2 caracteres." sem requisição; com 1 cidade carregar o clima
direto; com mais de 1 exibir a lista (linha 2 "município — estado, país",
omitindo município nulo/igual ao nome e partes nulas) e só carregar o clima da
cidade escolhida; com 0 exibir "Nenhuma cidade encontrada para "X"." + "Tente
"Cidade, UF" ou "Cidade, País"." sem componente de erro; desabilitar "Buscar"
com `aria-busy` mantendo o conteúdo anterior e reabilitá-lo quando a busca
termina, falha ou é substituída por uma ação mais recente; e exibir só o
resultado da ação mais recente.

#### Cenário: Termo inválido (SCN-027)

- DADO o campo "Cidade" com "a"
- QUANDO o Visitante do painel clica "Buscar"
- ENTÃO aparece "Digite ao menos 2 caracteres." associada ao campo e nenhuma requisição é feita

#### Cenário: Uma cidade carrega direto (SCN-029)

- DADO que a busca "Reykjavik" devolve 1 cidade
- QUANDO o Visitante do painel busca
- ENTÃO `/api/weather` é chamado com as coordenadas dela, sem lista

#### Cenário: Homônimos exigem escolha (SCN-030, SCN-031)

- DADO que a busca "São José" devolve 2 cidades
- QUANDO o Visitante do painel escolhe "Braço do Norte — Santa Catarina, Brasil"
- ENTÃO só então `/api/weather` é chamado com latitude -28.21344 e longitude -49.16383

#### Cenário: Nenhuma cidade (SCN-032)

- DADO que a busca "Xyzwq" devolve `[]`
- QUANDO o Visitante do painel busca
- ENTÃO aparece a mensagem de nenhuma cidade com a dica, sem `role="alert"`

#### Cenário: Busca mais recente vence (SCN-035)

- DADO uma busca pendente
- QUANDO o Visitante do painel dispara outra busca
- ENTÃO a primeira é cancelada e só o resultado da segunda aparece

#### Cenário: Escolha durante busca pendente (SCN-052)

- DADO a lista de "São José" exibida e uma busca por "Curitiba" pendente
- QUANDO o Visitante do painel escolhe "Braço do Norte — Santa Catarina, Brasil"
- ENTÃO a busca é cancelada, `/api/weather` é chamado com as coordenadas da opção e "Buscar" volta a ficar habilitado

### Comportamento: Exibição do clima atual no painel

O sistema deve exibir o placeholder de carregamento (mesma estrutura e altura
do cartão, `aria-busy="true"`, "Carregando clima" para leitor de tela) e, em
seguida, o cartão com nome e "estado, país" (partes nulas omitidas), ícone,
temperatura inteira em "°C", condição, Sensação térmica (inteiro em "°C"),
Umidade, Vento (inteiro, ex.: "12 km/h NE"), "Atualizado
às HH:mm (horário local)" e o crédito "Dados: Open-Meteo.com (CC BY 4.0)";
layout de 1 coluna abaixo de 768px e 3 colunas a partir dele, sem rolagem
horizontal em 375px; pulsação desligada com movimento reduzido.

#### Cenário: Cartão completo (SCN-036, SCN-037)

- DADO o clima de Curitiba sendo carregado
- QUANDO `/api/weather` responde temperatura 23.4, sensação 24.1, umidade 65, vento 11.9 NE, "Chuva fraca", 14:30
- ENTÃO o placeholder dá lugar ao cartão com "Curitiba", "Paraná, Brasil", "23°C", "24°C", "65%", "12 km/h NE", "Atualizado às 14:30 (horário local)" e o crédito

#### Cenário: Arredondamento (SCN-038)

- DADO temperaturas 23.5, -2.6 e -0.4
- QUANDO o cartão é exibido
- ENTÃO mostra "24°C", "-3°C" e "0°C"

#### Cenário: Layout responsivo (SCN-039, manual)

- DADO viewport de 375px e depois de 768px
- QUANDO o painel exibe placeholder e cartão
- ENTÃO não há rolagem horizontal, o layout muda de 1 para 3 colunas e as duas alturas são iguais

### Comportamento: Falhas no painel e "Tentar novamente"

O sistema deve exibir o componente de erro (`role="alert"`, título "Erro",
botão "Tentar novamente") com: 502 → "Serviço de clima indisponível. Tente
novamente em instantes."; 504 → "O serviço de clima demorou para responder.
Tente novamente."; resposta sem `ProblemDetail` (status 0 ou proxy com backend
fora) → "Não foi possível conectar ao servidor."; 400 → o `detail`; e repetir
a última requisição que falhou com os mesmos parâmetros ao clicar "Tentar
novamente", sem nova tentativa automática.

#### Cenário: Provedor indisponível (SCN-041)

- DADO que `/api/cities` responde 502 `ProblemDetail`
- QUANDO o Visitante do painel busca
- ENTÃO aparece o componente de erro com a mensagem de indisponibilidade

#### Cenário: Backend desligado (SCN-043)

- DADO que a requisição falha com status 0 ou com `500 text/plain` sem corpo
- QUANDO o Visitante do painel busca
- ENTÃO aparece "Não foi possível conectar ao servidor."

#### Cenário: Tentar novamente (SCN-045)

- DADO o componente de erro após falha de `/api/weather?latitude=…&longitude=…`
- QUANDO o Visitante do painel clica "Tentar novamente"
- ENTÃO a mesma requisição é feita de novo

### Comportamento: Clima da localização atual

O sistema deve, só no clique de "Usar minha localização" e com suporte do
navegador, pedir a posição (`enableHighAccuracy: false`, `timeout: 10000`,
`maximumAge: 600000`), mostrar "Localizando…" com o botão desabilitado e
carregar o clima das coordenadas com o rótulo "Sua localização" e coordenadas
com 2 casas; permissão negada → "Permissão de localização negada. Busque pelo
nome da cidade."; indisponível, timeout ou sem suporte → "Não foi possível
obter sua localização." (texto secundário, sem componente de erro); posição
que chega depois de uma ação mais nova é descartada; em qualquer desfecho da
localização o botão volta a ficar habilitado; se a localização falhar enquanto
um clima estava carregando, o placeholder é removido (o painel volta ao estado
inicial); a mensagem de localização fica na região `aria-live`; a mensagem de localização deixa
de ser exibida quando o Visitante do painel dispara uma nova ação (busca,
escolha, localização ou "Tentar novamente").

#### Cenário: Permissão concedida (SCN-046)

- DADO que o navegador concede a posição -27.6153, -48.6318
- QUANDO o Visitante do painel clica "Usar minha localização"
- ENTÃO `/api/weather` é chamado com essas coordenadas e o cartão mostra "Sua localização" e "-27.62, -48.63"

#### Cenário: Permissão negada (SCN-048)

- DADO que o navegador nega a permissão
- QUANDO o Visitante do painel clica "Usar minha localização"
- ENTÃO aparece a mensagem de permissão negada e a busca continua disponível

#### Cenário: Posição tardia (SCN-050)

- DADO uma localização pendente seguida de uma busca
- QUANDO o navegador devolve a posição
- ENTÃO nenhuma requisição de clima com essa posição é feita e o botão "Usar minha localização" volta a ficar habilitado
