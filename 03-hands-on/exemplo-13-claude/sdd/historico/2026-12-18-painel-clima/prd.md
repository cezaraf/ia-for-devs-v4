# Documento de Requisitos do Produto (PRD)

## Relação com incremento SDD

- Brief: `sdd/incrementos/painel-clima/brief.md`
- Insumo do solicitante: `prompt_3.md` (spec da funcionalidade) e regras de
  `.agents/rules/*.md`
- Contexto do projeto: Não existe
- Discovery relacionado: Não se aplica
- Contratos vivos relacionados: Nenhum contrato existente relacionado
- Reclassificação de rigor: não houve (`large` mantido — localização do
  visitante enviada a terceiro, múltiplas camadas, integração externa sem SLA e
  contrato público novo)
- Decisões do solicitante registradas em 2026-12-18 (respostas às perguntas do
  brief): só o prompt de permissão do navegador basta como aviso; o backend não
  registra coordenadas em log; uso educacional da Open-Meteo, sem SLA; papel de
  domínio "Visitante do painel"; crédito à Open-Meteo exigido pela licença
  CC BY 4.0 exibido como texto sem link (BR-017).

## Visão Geral

Hoje a aplicação exibe apenas o placeholder padrão do Angular e não entrega
valor a quem a acessa. Este incremento cria a primeira funcionalidade do
produto: um painel em que o Visitante do painel informa o nome de uma cidade
(ou pede a própria localização) e vê o clima atual dela — temperatura,
condição do tempo e indicadores —, em português e com unidades fixas.

Os dados vêm da Open-Meteo (geocodificação e previsão), consultada somente pelo
backend da aplicação; o navegador nunca fala com o provedor externo. O público
é anônimo (sem autenticação) e o uso é educacional.

## Objetivos

- O Visitante do painel chega ao clima atual de uma cidade com uma busca e, no
  máximo, uma escolha em lista (verificável pelos cenários de 1 e de mais de 1
  candidato).
- 100% das falhas de busca/consulta exibem mensagem em pt-BR com ação de
  "Tentar novamente", sem tela quebrada (verificável pelos cenários de 502, 504
  e backend inacessível).
- 0 requisições do navegador a domínios da Open-Meteo durante o uso do painel.

## Métricas de sucesso

- Todos os critérios de aceite de `prompt_3.md` aprovados no QA (etapa 08).
- Aba Network do navegador mostra apenas requisições a `/api/*` e às fontes do
  Google Fonts durante uma sessão completa (busca, escolha, localização, erro).
- Gates do projeto verdes: testes de backend, testes de frontend e build com
  pré-renderização; `GET /healthcheck` responde "OK".
- Métricas de uso/adoção em produção: fora de escopo (exigiriam instrumentação
  não prevista na spec — ver "Fora de escopo").

## Personas e histórias de usuário

### Persona primária — Visitante do painel

Pessoa anônima que acessa o painel para saber como está o tempo agora em uma
cidade ou no local onde está.

- Como Visitante do painel, quero buscar uma cidade pelo nome, para que eu veja
  a temperatura, a condição e os indicadores atuais dela.
- Como Visitante do painel, quero distinguir cidades homônimas pelo município,
  estado e país, para que eu escolha exatamente a cidade que procuro.
- Como Visitante do painel, quero ver o clima da minha localização atual com um
  clique, para que eu não precise digitar o nome de onde estou.
- Como Visitante do painel, quero tentar novamente quando o serviço falhar,
  para que eu obtenha o resultado sem redigitar a busca.

### Persona secundária — Visitante do painel que navega por teclado ou leitor de tela

- Como Visitante do painel que navega só por teclado, quero alcançar e acionar
  todos os controles com Tab, Enter e Espaço vendo o foco, para que eu use o
  painel sem mouse.
- Como Visitante do painel que usa leitor de tela, quero ouvir o carregamento,
  o resultado e os erros, para que eu acompanhe o estado do painel sem vê-lo.

## Principais funcionalidades

### RF-001 — Busca de cidade por nome

O Visitante do painel digita o nome de uma cidade (opcionalmente com
qualificador após vírgula, ex.: "São José, SC", "Paris, France") e aciona
"Buscar" pelo botão ou pela tecla Enter. O sistema devolve até 5 candidatos,
cada um com nome, município, estado e país.

### RF-002 — Validação do termo de busca

Antes de qualquer consulta, o painel valida o termo digitado; termo inválido
mostra mensagem associada ao campo e nenhuma consulta é feita.

### RF-003 — Resolução dos candidatos

Conforme a quantidade de candidatos: 1 carrega o clima direto; mais de 1 exibe
a lista para escolha e só carrega o clima após a escolha (pelas coordenadas do
candidato escolhido); 0 informa que nenhuma cidade foi encontrada, com dica de
qualificador.

### RF-004 — Exibição do clima atual

O painel exibe, para o local resolvido: nome do local e "estado, país";
temperatura (°C); condição do tempo em pt-BR com ícone (dia/noite); sensação
térmica (°C); umidade relativa (%); vento (km/h + ponto cardeal); horário
local da medição ("Atualizado às HH:mm (horário local)"); e o crédito à fonte
dos dados (BR-017).

### RF-005 — Clima da localização atual

O botão "Usar minha localização" obtém latitude/longitude do navegador (a
permissão só é pedida no clique) e exibe o clima com o rótulo "Sua
localização" e as coordenadas, sem nome de cidade.

### RF-006 — Indicação de progresso

Enquanto busca, o botão "Buscar" fica desabilitado e o conteúdo anterior
permanece; enquanto carrega o clima, um placeholder com a mesma estrutura do
cartão de clima é exibido; enquanto obtém a localização, o botão de
localização fica desabilitado com o texto "Localizando…".

### RF-007 — Falhas e "Tentar novamente"

Falhas de busca ou de consulta de clima exibem um componente de erro com
mensagem específica e o botão "Tentar novamente", que repete a última consulta
que falhou com os mesmos parâmetros.

## Regras de negócio

- BR-001: O termo de busca, após remover espaços nas extremidades, tem de 2 a
  100 caracteres. O campo aceita no máximo 100 caracteres; termo vazio, só com
  espaços ou com 1 caractere exibe "Digite ao menos 2 caracteres." associada ao
  campo, e nenhuma consulta é feita.
- BR-002: A consulta de cidades rejeita (sem chamar o provedor) termo ausente
  ou fora de 2–100 caracteres após trim, com a mensagem "O parâmetro 'name'
  deve ter entre 2 e 100 caracteres."
- BR-003: Só locais habitados (classificação do provedor iniciada por `PPL`)
  são candidatos; aeroportos, bases e demais locais não habitados são
  descartados. São mantidos os 5 primeiros na ordem devolvida pelo provedor.
  Resposta sem resultados ou sem nenhum local habitado equivale a nenhuma
  cidade.
- BR-004: Cada candidato da lista mostra o nome na linha 1 e "município —
  estado, país" na linha 2, omitindo o município quando nulo ou igual ao nome
  e omitindo partes nulas (ex.: "Santa Catarina, Brasil" e "Braço do Norte —
  Santa Catarina, Brasil").
- BR-005: Com exatamente 1 candidato o clima é carregado direto, sem lista; com
  mais de 1 nenhuma consulta de clima ocorre até a escolha; com 0 é exibido
  "Nenhuma cidade encontrada para "X"." + "Tente "Cidade, UF" ou "Cidade,
  País"." como texto neutro (não é erro).
- BR-006: A consulta de clima por coordenadas exige latitude em [-90, 90] e
  longitude em [-180, 180], ambas numéricas; caso contrário é rejeitada (sem
  chamar o provedor) com a mensagem "Os parâmetros 'latitude' (-90 a 90) e
  'longitude' (-180 a 180) são obrigatórios."
- BR-007: Descrição e ícone da condição derivam do código WMO e de dia/noite:

  | Código(s) | Descrição | Ícone dia / noite |
  |---|---|---|
  | 0 | Céu limpo | `sunny` / `bedtime` |
  | 1, 2 | Predominantemente limpo; Parcialmente nublado | `partly_cloudy_day` / `partly_cloudy_night` |
  | 3 | Nublado | `cloud` |
  | 45, 48 | Nevoeiro; Nevoeiro com geada | `foggy` |
  | 51, 53, 55 | Garoa fraca; Garoa moderada; Garoa intensa | `rainy` |
  | 56, 57 | Garoa congelante fraca; Garoa congelante intensa | `weather_mix` |
  | 61, 63, 65 | Chuva fraca; Chuva moderada; Chuva forte | `rainy` |
  | 66, 67 | Chuva congelante fraca; Chuva congelante forte | `weather_mix` |
  | 71, 73, 75, 77 | Neve fraca; Neve moderada; Neve forte; Grãos de neve | `weather_snowy` |
  | 80, 81, 82 | Pancadas de chuva fracas; Pancadas de chuva moderadas; Pancadas de chuva violentas | `rainy` |
  | 85, 86 | Pancadas de neve fracas; Pancadas de neve fortes | `weather_snowy` |
  | 95, 96, 99 | Trovoada; Trovoada com granizo fraco; Trovoada com granizo forte | `thunderstorm` |
  | qualquer outro | Condição desconhecida | `cloud` |

  Ícone único (sem par dia/noite) vale para ambos os períodos.
- BR-008: A direção do vento em graus é convertida em um de 8 pontos cardeais
  — N, NE, L, SE, S, SO, O, NO — pelo índice `round(graus / 45) % 8`.
- BR-009: Unidades fixas: temperatura e sensação em °C, vento em km/h, umidade
  em %; horário no fuso do local consultado; nomes de locais em português; sem
  seletor de unidade.
- BR-010: A temperatura é exibida arredondada para inteiro seguida de "°C"; as
  coordenadas de "Sua localização" são exibidas com 2 casas decimais. A
  sensação térmica segue o mesmo formato da temperatura (inteiro + "°C") e o
  vento é exibido arredondado para inteiro + " km/h" + ponto cardeal (exemplo
  da spec: 11.9 → "12 km/h NE"); a umidade já chega inteira (+ "%").
- BR-011: Quando uma nova busca ou escolha é disparada antes da anterior
  responder, só o resultado da mais recente é exibido; resposta antiga nunca
  sobrescreve a mais nova.
- BR-012: "Tentar novamente" repete a última consulta que falhou, com os mesmos
  parâmetros; não há nova tentativa automática.
- BR-013: Mensagens de falha de consulta (componente de erro, título "Erro"):
  provedor indisponível → "Serviço de clima indisponível. Tente novamente em
  instantes."; provedor sem resposta a tempo → "O serviço de clima demorou para
  responder. Tente novamente."; backend inacessível → "Não foi possível
  conectar ao servidor."; rejeição de parâmetro inesperada → a mensagem
  devolvida pelo backend.
- BR-014: Falhas do provedor externo são classificadas pelo backend em
  "indisponível" (resposta de erro, falha de conexão ou dados inválidos/
  incompletos, incluindo clima sem dados atuais) e "sem resposta a tempo"
  (limite de conexão de 3 s ou de leitura de 5 s excedido), com as mensagens
  "Serviço de clima indisponível." e "O serviço de clima não respondeu a tempo."
- BR-015: A localização só é solicitada ao navegador no clique de "Usar minha
  localização", com prazo de 10 s e reaproveitamento de posição de até
  10 minutos, sem alta precisão. Permissão negada → "Permissão de localização
  negada. Busque pelo nome da cidade."; posição indisponível, prazo esgotado ou
  navegador sem suporte → "Não foi possível obter sua localização." Essas
  mensagens aparecem como texto secundário inline (não como componente de
  erro) e a busca por nome continua funcionando.
- BR-016: O termo de busca (após trim) é repassado ao provedor sem
  interpretação própria do qualificador; quem resolve "Cidade, UF" ou "Cidade,
  País" é o próprio provedor (comportamento verificado em 2026-12-18 — ver
  "Dependências implícitas não declaradas").
- BR-017: Todo cartão de clima exibe o crédito "Dados: Open-Meteo.com (CC BY
  4.0)" como texto simples, sem link (licença dos dados da Open-Meteo; decisão
  do solicitante em 2026-12-18). O placeholder de carregamento reserva o mesmo
  espaço para manter a mesma altura do cartão (RNF-006).

## Requisitos não funcionais

- RNF-001 (privacidade/arquitetura): o navegador só se comunica com o backend
  da aplicação (`/api/*`) e com o Google Fonts; nenhum endereço do provedor de
  clima é conhecido ou chamado pelo frontend.
- RNF-002 (privacidade): latitude e longitude do Visitante do painel não são
  registradas em log nem persistidas pelo backend (decisão do solicitante,
  2026-12-18); nenhuma consulta é armazenada (sem banco, cache ou histórico).
- RNF-003 (segurança): respostas de erro do backend nunca expõem stack trace,
  mensagem de exceção ou conteúdo devolvido pelo provedor externo.
- RNF-004 (resiliência): limite de 3 s para conectar e 5 s para ler do
  provedor externo; sem nova tentativa automática e sem cache.
- RNF-005 (acessibilidade, WCAG AA): contraste mínimo 4,5:1 em texto e 3:1 em
  bordas de controle; foco visível (contorno branco de 2 px) em todo controle;
  todo controle acionável por teclado; Enter no campo envia a busca; região de
  resultado anunciada de forma educada; erro anunciado como alerta;
  carregamento marcado como ocupado com texto "Carregando clima" para leitor de
  tela; ícones decorativos ocultos de tecnologias assistivas; caixa alta só
  visual; pulsação do carregamento desligada com preferência de movimento
  reduzido; alvos de toque ≥ 48 px.
- RNF-006 (responsividade): em 375 px de largura não há rolagem horizontal,
  formulário empilhado e indicadores em 1 coluna; a partir de 768 px,
  formulário em linha e indicadores em 3 colunas; placeholder de carregamento e
  cartão de clima com altura mínima de 360 px e mesma altura final nos dois
  tamanhos.
- RNF-007 (identidade visual): tema escuro único conforme
  `.agents/rules/design-system.md` (cores, tipografia Roboto, ícones Material
  Symbols Sharp, tamanhos, espaçamentos, sem sombra e sem cantos
  arredondados); acento dourado só no botão "Buscar"; vermelho só no ícone,
  título e borda do erro.
- RNF-008 (idioma): todos os textos da interface em pt-BR; título da página
  "Clima".
- RNF-009 (pré-renderização): a página inicial é gerada no build sem acessar
  recursos exclusivos do navegador e sem consultas ao backend na renderização
  inicial.
- RNF-010 (não regressão): `GET /healthcheck` continua respondendo "OK"; testes
  de backend, testes de frontend e build (com pré-renderização) passam; nenhuma
  dependência Maven ou npm nova.

## Experiência do usuário

Fluxo principal: o painel abre com o título "Clima" e a mensagem "Digite uma
cidade para ver o clima agora.". O Visitante do painel busca pelo nome ou usa a
localização; o resultado aparece na região de resultado, que é anunciada a
leitores de tela.

Estados da região de resultado: inicial (mensagem acima), buscando (botão
"Buscar" desabilitado e ocupado, conteúdo anterior mantido), escolhendo (lista
de candidatos), vazio (mensagem de nenhuma cidade + dica), carregando
(placeholder com a estrutura do cartão), sucesso (cartão de clima) e erro
(componente de erro com "Tentar novamente"). Em paralelo, localizando (botão de
localização desabilitado com "Localizando…").

Cartão de clima: nome do local (ou "Sua localização" + coordenadas) e "estado,
país"; ícone da condição; temperatura em destaque; descrição da condição;
grade com Sensação térmica, Umidade e Vento ("12 km/h NE"); "Atualizado às
HH:mm (horário local)"; crédito "Dados: Open-Meteo.com (CC BY 4.0)".

```mermaid
flowchart TD
    A[Visitante abre o painel] --> B{Ação}
    B -->|Buscar nome| C{Termo válido?}
    C -->|não| D[Mensagem inline no campo]
    C -->|sim| E{"Candidatos habitados [?]"}
    E -->|0| F[Nenhuma cidade + dica]
    E -->|mais de 1| G[Lista: Visitante escolhe]
    E -->|1| H["Cartão de clima [?]"]
    G --> H
    B -->|Usar minha localização| I{Permissão e posição}
    I -->|ok| H
    I -->|negada / falhou| J[Mensagem inline secundária]
```

`[?]`: depende da Open-Meteo, sem SLA (uso educacional aceito pelo solicitante).
Falhas em E ou H levam ao componente de erro com "Tentar novamente" (RF-007).

## Restrições e dependências

### Dependências explícitas

- Open-Meteo Geocoding (busca de cidades por nome, em português) e Open-Meteo
  Forecast (clima atual por coordenadas, fuso automático), consultadas só pelo
  backend; uso educacional (decisão do solicitante, 2026-12-18). Mapeamento da
  integração:
  - API e formato: endpoints, parâmetros e campos JSON usados definidos em
    `prompt_3.md` (`<api_contracts>`).
  - Autenticação: nenhuma — API pública sem chave (consulta manual sem chave
    respondeu normalmente em 2026-12-18).
  - Rate limit (uso não comercial): menos de 10.000 chamadas/dia, 5.000/hora e
    600/minuto (fonte: https://open-meteo.com/en/terms, consultada em
    2026-12-18). Nenhum requisito depende desse valor (sem retry, sem cache);
    resposta de recusa por excesso é uma resposta de erro e cai em
    "indisponível" (BR-014).
  - SLA: inexistente — os termos não garantem fornecimento ininterrupto;
    aceito pelo solicitante; indisponibilidade coberta por BR-013/BR-014.
  - Licença dos dados: CC BY 4.0, com crédito à fonte (BR-017).
- Geolocalização do navegador (permissão do Visitante do painel).
- Google Fonts (Roboto e Material Symbols Sharp) carregados pelo navegador.
- Backend Spring Boot e frontend Angular existentes no monorepo, e as regras de
  `.agents/rules/*.md`.

### Dependências implícitas não declaradas

- Saída de rede do backend para os domínios da Open-Meteo.
- Contexto seguro (HTTPS ou `localhost`) para o navegador liberar a
  geolocalização; fora dele o botão cai em "Não foi possível obter sua
  localização."
- Roteamento de `/api/*` até o backend: definido só para o ambiente de
  desenvolvimento (proxy do servidor de desenvolvimento); a publicação em outro
  ambiente não faz parte desta entrega.
- Verificação feita na triagem do PRD (2026-12-18), consulta manual à
  Geocoding: o provedor já interpreta o qualificador após vírgula ("São José,
  SC" → só resultados de Santa Catarina; "Paris, France" → só França) e os
  exemplos da spec se confirmam ("Reykjavik" → 1 local habitado + 1 aeroporto;
  "Curitiba" → 7 locais habitados + 2 aeroportos). Os dados do provedor podem
  mudar com o tempo; testes automatizados não dependem deles.

### Compliance e privacidade (LGPD)

- Coordenadas obtidas pela geolocalização são dado pessoal (localização de
  pessoa identificável). Fluxo: navegador → backend → Open-Meteo (terceiro,
  possivelmente fora do Brasil).
- Decisões do solicitante (2026-12-18): o prompt de permissão do navegador,
  acionado só no clique, é o aviso suficiente (sem texto próprio no painel); o
  backend não registra coordenadas em log (RNF-002).
- Mitigações já previstas: permissão só sob ação explícita; nenhuma
  persistência, cache ou histórico; o IP do Visitante do painel não chega à
  Open-Meteo, pois a consulta parte do backend.
- Risco residual para revisão humana: transferência a terceiro possivelmente
  internacional sem aviso próprio; o navegador também expõe o IP do Visitante
  do painel ao Google Fonts (previsto pelo design system). Aceitos no contexto
  educacional; reavaliar se o uso deixar de ser educacional.
- A busca por nome de cidade não envolve dado pessoal.
- Licença (não LGPD): os dados da Open-Meteo exigem crédito (CC BY 4.0),
  atendido por BR-017.

## Impacto no contrato vivo

- clima: NOVO
- Requisitos que devem virar impacto contratual: RF-001 a RF-007; BR-001 a
  BR-017; RNF-001 a RNF-004 (consulta de cidades e consulta de clima por
  coordenadas expostas pelo backend, com respostas de sucesso e de erro
  definidas em `prompt_3.md`, e o comportamento do painel).
- `GET /healthcheck` entra só como invariante de não regressão (RNF-010), sem
  contrato próprio nesta entrega (PRM-002).

## Fora de escopo

- Histórico, favoritos, previsão de dias futuros e seletor de unidade.
- Geocodificação reversa (nome da cidade a partir das coordenadas) e qualquer
  outro provedor de clima ou geocodificação.
- Chamada do frontend direto à Open-Meteo.
- Cache, banco de dados, autenticação, i18n, novas rotas, nova tentativa
  automática, configuração de CORS e proxy no servidor SSR.
- Aviso de privacidade próprio no painel (decisão do solicitante: basta o prompt do
  navegador).
- Instrumentação de uso/analytics e métricas de adoção.
- Publicação em ambiente além do desenvolvimento local.

## Flags de risco de especificação

- `[ESPECIFICAÇÃO INVENTADA]`: Nenhuma — limites (3 s, 5 s, 10 s, 10 min, 5
  candidatos, 2–100 caracteres, 360 px, 768 px) vêm de `prompt_3.md` e
  `.agents/rules/`.
- `[DEPENDÊNCIA NÃO MAPEADA]`: Nenhuma — Open-Meteo mapeada em "Dependências
  explícitas" (API, formato, autenticação, rate limit com fonte, ausência de
  SLA aceita pelo solicitante e licença).
- `[VIABILIDADE TÉCNICA SILENCIOSA]`: Nenhuma — qualificador após vírgula e
  filtro de locais habitados confirmados contra a Geocoding real; detecção de
  tempo esgotado e de dados inválidos fica para a TechSpec.
- `[GOLD PLATING]`: Nenhuma no escopo — aviso de privacidade próprio e redução
  de precisão das coordenadas foram considerados e deixados de fora. O crédito
  à Open-Meteo (BR-017) não está em `prompt_3.md`, mas decorre da licença dos
  dados e foi aprovado pelo solicitante (2026-12-18).

## Premissas assumidas

- PRM-001: o papel único do produto é o Visitante do painel (anônimo, sem
  autenticação) — confirmado pelo solicitante em 2026-12-18.
- PRM-002: o contrato vivo desta entrega cobre só o domínio `clima`;
  `GET /healthcheck` e o shell da aplicação seguem sem contrato próprio, apenas
  como invariantes de não regressão (a spec só exige que `/healthcheck`
  continue respondendo "OK") — pendente de confirmação.

## Perguntas em aberto

Nenhuma bloqueante. Não bloqueantes:

1. `GET /healthcheck` deve ganhar contrato vivo próprio (ex.: domínio
   `plataforma`) em algum incremento futuro? → sem resposta, a lacuna
   registrada no brief persiste após o fechamento.

## Sugestões para `sdd/contexto-projeto.md` (opcional)

- Papel de domínio: Visitante do painel (anônimo, sem autenticação).
- Integrador: Open-Meteo (Geocoding e Forecast), uso educacional, sem chave e
  sem SLA; rate limit não comercial < 10.000/dia, 5.000/hora, 600/minuto
  (open-meteo.com/en/terms, 2026-12-18); dados CC BY 4.0 com crédito textual
  na UI; reavaliar termos se o uso deixar de ser educacional.
- Privacidade: coordenadas do navegador não são registradas em log nem
  persistidas; o prompt de permissão do navegador é o aviso aceito.
- Glossário: "local habitado" = classificação `PPL*` da Geocoding; "ponto
  cardeal" em pt-BR (L = leste, O = oeste, SO, NO).
