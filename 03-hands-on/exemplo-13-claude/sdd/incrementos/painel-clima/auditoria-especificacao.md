# Auditoria de especificação — painel-clima

## Resumo

- Status: PRONTO
- Data: 2026-12-18
- Escopo auditado: `incremento.yaml`, `brief.md`, `prd.md`, `techspec.md`,
  `adrs/adr-001` a `adr-005`, `execucao.md`,
  `impacto-contratual/clima/contrato.md`, `tasks/INDEX.md`,
  `tasks/task_01.md` a `task_08.md`, `tasks/feature/001__task.feature` a
  `008__task.feature` e `sdd/contratos/` (vazio). Fontes cruzadas: a solicitação
  bruta `prompt_3.md`, as regras `.agents/rules/*.md` e o código-base atual
  (`backend/pom.xml`, `application.properties`, `frontend/package.json`,
  `angular.json`, `src/index.html`, `src/styles.css`, `src/app/*`).
  `sdd/contexto-projeto.md` e `sdd/discovery/` não existem. Prompts usados: as
  cópias locais `sdd/prompts/_comum.md` e `sdd/prompts/04-auditar-especificacao.md`,
  que seguem o layout `sdd/incrementos/` deste projeto.

Ciclo executado: auditar → corrigir (achados P2/P3 técnicos/documentais) →
verificar (checklist reexecutado e `sdd validate painel-clima`). Nenhum achado
P0/P1 foi encontrado. Nenhum achado exige decisão de produto.

## Achados

| ID | Severidade | Arquivo | Descrição | Evidência | Correção recomendada | Status |
| --- | --- | --- | --- | --- | --- | --- |
| AUD-001 | P2 | `tasks/feature/005__task.feature` | O SCN-035 verificava só o cancelamento da primeira busca. Não verificava o resultado exigido pelo critério de aceite ("só o resultado da última aparece"). | `prompt_3.md` (critério "disparo uma busca e, antes de responder, disparo outra"); impacto `clima` (Cenário "Busca mais recente vence"); TST-035 ("só o último resultado exibido"). | Acrescentar ao SCN-035 o passo "E, quando a resposta de "São José" chega, só a lista de cidades de "São José" é exibida". | RESOLVIDO |
| AUD-002 | P2 | `techspec.md`, `tasks/feature/005__task.feature`, `tasks/feature/008__task.feature`, `task_05.md`, `task_08.md`, impacto `clima` | A TechSpec não previa liberar os indicadores de progresso quando uma ação pendente é substituída. Com a lista ou o "Tentar novamente" ainda visíveis durante uma busca, uma ação mais nova cancela a busca sem `next`/`error`. O `searching` ficaria `true` e o "Buscar" desabilitado. O Enter também deixaria de enviar o formulário, porque a submissão implícita não ocorre com o botão padrão desabilitado. Do mesmo modo, uma posição descartada por `seq` deixaria o botão em "Localizando…". Além disso, `onRetry` não incrementava `seq` e `geoMessage` nunca era limpo. | TechSpec `WeatherPanel` (antes: "`seq` incrementado em `onSearch`, `onSelect` e `onLocate`", sem regra de liberação); `prompt_3.md` ("conteúdo anterior mantido" em `searching`); BR-011. | Registrar na TechSpec e num complemento do ADR-004: `searching` volta a `false` também no cancelamento. O `finalize` precisa de guarda de `seq`, porque roda também no `unsubscribe()` e, sem a guarda, cancelar a busca A zeraria o estado ocupado da busca B. Registrar ainda: `locating` volta a `false` em todo callback, `seq` também em `onRetry` e `geoMessage` limpo a cada nova ação (cláusula no impacto e no TST-048). Criar o SCN-052/TST-052 (escolha durante busca pendente). Estender o SCN-035/TST-035 ("Buscar" ocupado até a segunda busca responder) e o SCN-050/TST-050 (reabilitação do botão). Ajustar as subtasks 5.3 e 8.3. | RESOLVIDO |
| AUD-003 | P3 | `techspec.md`, `task_06.md`, impacto `clima` | O subtítulo "estado, país" do `WeatherCard` não tinha regra para partes nulas, e `admin1`/`country` podem ser `null` pelo contrato. Nada impedia exibir "null, Brasil". | TechSpec `WeatherCard` (antes: "subtítulo (`admin1, country` …)"); `prompt_3.md` `<api_contracts>` (`admin1`/`country`: string \| null); a BR-004 vale só para a lista. | Aplicar ao subtítulo a mesma omissão de partes nulas da BR-004 e cobrir o caso `admin1` nulo no TST-037. | RESOLVIDO |
| AUD-004 | P2 | `techspec.md`, `tasks/feature/004__task.feature`, `task_04.md`, `task_05.md` | Falha de contraste no hover da lista. O texto secundário `#969696` sobre o fundo de hover do item (`#494949`, `--color-surface-raised`) tem 3,04:1, abaixo dos 4,5:1 exigidos. A TechSpec não definia a cor da linha 2, e `design-system.md` manda usar `#969696` em todo texto secundário. | Cálculo WCAG: `#969696`/`#494949` = 3,04:1; `#969696`/`#202020` = 5,51:1; `#FFFFFF`/`#494949` = 9,0:1. Fontes: `accessibility.md` (4,5:1) e `design-system.md` (Hover "Item de lista: fundo `--color-surface-raised`"; "Texto secundário sempre `#969696`"). | Linha 2 em `text-text-muted` em repouso e `group-hover:text-text` no hover, só com tokens existentes. Estender o SCN-026/TST-026 (manual) para medir o hover dos itens. | RESOLVIDO |
| AUD-005 | P2 | `tasks/feature/003__task.feature`, `task_03.md`, `tasks/INDEX.md`, `execucao.md`, impacto `clima`, `techspec.md` | O RNF-002 (coordenadas fora do log) não tinha `SCN`, e o TST-051 ficava órfão de cenário. O INDEX também atribuía a linha à FEAT-003, que a task_03 não atende. | INDEX (antes: "RNF-002 \| — \| FEAT-003 \| … \| — (derivado de RNF) \| task_03"); impacto "Falhas do provedor…" cita o RNF-002 sem cenário. | Criar o SCN-051 (Esquema com 200/502/504 e log sem as coordenadas: happy path + borda) no `003__task.feature`, ligado ao TST-051. Corrigir a FEAT para FEAT-002 e sincronizar INDEX, `execucao.md` e impacto. | RESOLVIDO |
| AUD-006 | P3 | `prd.md` | Divergência entre TechSpec e PRD no arredondamento. A BR-010 só definia o arredondamento da temperatura, mas a TechSpec e o SCN-037 também arredondam a sensação térmica (24.1 → "24°C") e o vento (11.9 → "12 km/h"). O vento tem origem na spec; a sensação térmica é extensão por consistência. | `prompt_3.md` (`WeatherCard`: Vento "12 km/h NE", com `windSpeed` 11.9 no exemplo da API); TechSpec `WeatherCard` ("temperatura, sensação e vento com `Math.round`"). | Estender a BR-010 com o formato da sensação (inteiro + "°C") e do vento (inteiro + " km/h" + ponto cardeal). A confirmação da sensação fica como pergunta não bloqueante. | RESOLVIDO |
| AUD-007 | P3 | impacto `clima`, `tasks/INDEX.md`, `execucao.md` | O Comportamento "Validação de parâmetros da API de clima" tinha só cenários de rejeição (SCN-014, SCN-016). O caminho de aceite estava em outros Comportamentos, e a cobertura mínima pede happy path + borda. | Impacto `clima` (antes: só SCN-014 e SCN-016 na seção); SCN-013 (limites ±90/±180) e SCN-015 (termo aparado) já existiam. | Listar SCN-013/SCN-015 como aceite no Comportamento de validação, no INDEX e na `execucao.md`. | RESOLVIDO |
| AUD-008 | P3 | `tasks/feature/004__task.feature`, `task_04.md` | A região de resultado com `aria-live="polite"` (RNF-005, `accessibility.md`) não tinha teste planejado. | Subtask 5.7 citava a validação, mas nenhum SCN/TST a verificava. | Acrescentar ao SCN-021/TST-021 a asserção `aria-live="polite"`. | RESOLVIDO |
| AUD-009 | P3 | `execucao.md` | A coluna de RF/RNF da rastreabilidade canônica divergia do INDEX nas linhas das tasks 01, 04, 05, 06, 07 e 08. | `execucao.md` (antes: "RNF-001, RNF-005, RNF-008" para task_04) × INDEX ("RNF-001, RNF-005, RNF-007, RNF-008, RNF-009"). | Sincronização mínima das linhas com o INDEX (só a coluna "Item" e os novos SCN/TST). | RESOLVIDO |
| AUD-010 | P3 | impacto `clima`, `prd.md` (PRM-002) | O impacto `clima` registra comportamentos que valem para qualquer rota: `ProblemDetail` para 404/405/500 com o detail "Erro interno do servidor." (texto fora da spec) e o SCN-020 (healthcheck). Já a PRM-002 diz que healthcheck e shell não têm contrato próprio e está "pendente de confirmação". | TechSpec "Efeito global do `WeatherExceptionHandler`"; PRD PRM-002 e "Perguntas em aberto" 1. | Aceito: decorre de `error-handling.md` ("toda resposta de erro em `ProblemDetail`") e `backend.md` ("converte tudo"). Reavaliar no fechamento (10) se esses itens migram para um domínio `plataforma`. | ACEITO |
| AUD-011 | P3 | impacto `clima` | O impacto cita detalhes da chamada externa (`count=10`, `language=pt`, `timezone=auto`, `PPL*`), na fronteira entre comportamento e implementação. | Comportamentos "Busca de cidades habitadas" e "Clima atual por coordenadas". | Aceito: são parte do `<api_contracts>` da spec e determinam o resultado observável (até 5 locais habitados, nomes em pt, horário local). | ACEITO |
| AUD-012 | P3 | `task_01.md`, `task_03.md`, `task_05.md` | Granularidade das tasks: a task_05 é `high` (10 SCN, 2 componentes + container), e as tasks 01 e 03 atendem 3 FEATs. | INDEX (tabela de tasks e FEATs). | Aceito: cada task fica numa só camada e numa só capacidade técnica (client, API, busca no painel). Dividir mais criaria dependências artificiais. | ACEITO |
| AUD-013 | P3 | `task_01.md`, `task_03.md` | Os valores de timeout de 3 s/5s (RNF-004) não têm teste automatizado próprio. Os testes cobrem só a tradução das exceções de timeout (SCN-007/SCN-018). | Subtask 1.1 e TST-007; as propriedades `spring.http.clients.connect-timeout` e `read-timeout` existem no metadata do `spring-boot-http-client` 4.0.6 (conferido no `~/.m2`). | Conferir `application.properties` na review (07); um teste opcional pode ler as propriedades no contexto. | ACEITO |

## Conflitos

| ID | Fontes em conflito | Decisão necessária | Recomendação |
| --- | --- | --- | --- |
| CF-001 | `error-handling.md` (status 0 → "Não foi possível conectar ao servidor.") × comportamento medido do proxy do `ng serve` (`500 text/plain` vazio com o backend desligado) × critério de aceite da spec | Já decidida no ADR-003 (desvio consciente; a spec prevalece) | Manter: classificar pela presença de `ProblemDetail`. O TST-043 cobre status 0 e `500 text/plain`. |
| CF-002 | `constraints.md` ("não adicione nada fora da spec") × BR-017 (crédito "Dados: Open-Meteo.com (CC BY 4.0)", `[GOLD PLATING]` fora de `prompt_3.md`) | Já decidida pelo solicitante (PRD, linhas 14–18 e 378–381; exigência da licença CC BY 4.0) | Manter, com evidência textual registrada. |
| CF-003 | Template do passo 03 (subtask "runner BDD estrito") × `constraints.md` (proibido adicionar dependências Maven/npm, como Cucumber e Playwright) | Já decidida no ADR-005 | Manter a rastreabilidade pelo nome do teste (`@DisplayName`/`it('SCN-…')`) e `@MANUAL-ONLY` justificado para layout, foco, contraste e Network. |
| CF-004 | `design-system.md` (texto secundário sempre `#969696`; hover do item `#494949`) × `accessibility.md` (4,5:1) | Técnica, resolvida no AUD-004 | `group-hover:text-text` na linha 2, sem token novo. |
| CF-005 | PRD PRM-002 (healthcheck sem contrato) × impacto `clima` (SCN-020 e formato global de erro) | Não bloqueante; ver o AUD-010 | Decidir no fechamento (10), junto com a pergunta 2 abaixo. |

## Rastreabilidade

| RF/RNF | BR | FEAT | Comportamento | SCN | Task | Teste planejado | Status |
| --- | --- | --- | --- | --- | --- | --- | --- |
| RF-001 | BR-001, BR-003, BR-004, BR-005, BR-016 | FEAT-001 | Busca de cidades habitadas; Busca e escolha de cidade no painel | SCN-001..SCN-004, SCN-012, SCN-015, SCN-027..SCN-035, SCN-052 | task_01, task_03, task_05 | TST-001..TST-004, TST-012, TST-015, TST-027..TST-035, TST-052 | OK |
| RF-002 | BR-001, BR-002, BR-006 | FEAT-001 | Validação de parâmetros da API de clima; Busca e escolha de cidade no painel | SCN-014, SCN-016, SCN-027 (aceite: SCN-013, SCN-015) | task_03, task_05 | TST-014, TST-016, TST-027 | OK |
| RF-003 | BR-005 | FEAT-001 | Busca e escolha de cidade no painel | SCN-029..SCN-032 | task_05 | TST-029..TST-032 | OK |
| RF-004 | BR-006..BR-010, BR-017 | FEAT-002 | Clima atual por coordenadas; Exibição do clima atual no painel | SCN-005, SCN-008..SCN-011, SCN-013, SCN-036..SCN-039 | task_01, task_02, task_03, task_06 | TST-005, TST-008..TST-011, TST-013, TST-036..TST-038; TST-039 (QA manual) | OK |
| RF-005 | BR-010, BR-011, BR-015 | FEAT-003 | Clima da localização atual | SCN-046..SCN-050 | task_08 | TST-046..TST-050 | OK |
| RF-006 | BR-011 | FEAT-001, FEAT-002, FEAT-003 | Busca e escolha; Exibição; Localização | SCN-034, SCN-036, SCN-047, SCN-052 | task_05, task_06, task_08 | TST-034, TST-036, TST-047, TST-052 | OK |
| RF-007 | BR-012, BR-013, BR-014 | FEAT-004 | Falhas do provedor e erros padronizados; Falhas no painel e "Tentar novamente" | SCN-006, SCN-007, SCN-017, SCN-018, SCN-041..SCN-045 | task_01, task_03, task_07 | TST-006, TST-007, TST-017, TST-018, TST-041..TST-045 | OK |
| RNF-001 | — | FEAT-005 | Painel inicial e cliente da API | SCN-022, SCN-023, SCN-024 (`@MANUAL-ONLY`) | task_04 | TST-022, TST-023; TST-024 (QA manual + grep de apoio) | OK |
| RNF-002 | — | FEAT-002, FEAT-003 | Falhas do provedor e erros padronizados (sem coordenadas em log) | SCN-051 | task_03 (task_08 sem log/armazenamento no frontend) | TST-051 | OK (após o AUD-005) |
| RNF-003 | — | FEAT-004 | Falhas do provedor e erros padronizados | SCN-017, SCN-018, SCN-019 | task_01, task_03 | TST-017..TST-019 (`detail` exato) | OK |
| RNF-004 | BR-014 | FEAT-004 | Falhas do provedor e erros padronizados | SCN-007, SCN-018 | task_01, task_03 | TST-007, TST-018 | OK (valores de configuração: AUD-013) |
| RNF-005 | — | FEAT-005 (+ FEAT-001..004) | Painel inicial; Busca e escolha; Exibição; Falhas no painel | SCN-021, SCN-025, SCN-026, SCN-027, SCN-034, SCN-036, SCN-040, SCN-041 | task_04..task_08 | TST-021, TST-027, TST-034, TST-036, TST-041; TST-025, TST-026, TST-040 (QA manual) | OK |
| RNF-006 | — | FEAT-002 | Exibição do clima atual no painel | SCN-039 (`@MANUAL-ONLY`) | task_06 | TST-039 (QA manual) | OK |
| RNF-007 | — | FEAT-005 | Painel inicial; Exibição | SCN-026, SCN-039 (`@MANUAL-ONLY`) | task_04, task_06 | TST-026, TST-039 (QA manual) | OK |
| RNF-008 | — | FEAT-005 | Painel inicial e cliente da API | SCN-021 | task_04 | TST-021 | OK |
| RNF-009 | — | FEAT-005, FEAT-003 | Painel inicial; Localização | SCN-021 + gate `npx ng build` (prerender) | task_04, task_08 | TST-021; gate de build | OK |
| RNF-010 | — | FEAT-005 | Falhas do provedor e erros padronizados (healthcheck) | SCN-020 | task_03 (+ gates de todas as tasks) | TST-020; `./mvnw test`, `npx ng test`, `npx ng build` | OK |

## Impactos contratuais

| Domínio | NOVO | ALTERADO | REMOVIDO | Conflito com contrato vivo | Status |
| --- | --- | --- | --- | --- | --- |
| clima | 9 Comportamentos: Busca de cidades habitadas; Validação de parâmetros da API de clima; Clima atual por coordenadas; Falhas do provedor e erros padronizados; Painel inicial e cliente da API; Busca e escolha de cidade no painel; Exibição do clima atual no painel; Falhas no painel e "Tentar novamente"; Clima da localização atual | — | — | Nenhum. `sdd/contratos/` está vazio; o contrato inicial está justificado no próprio impacto, no brief e no PRD. | OK |

## Cobertura backend/frontend

| Camada | Tasks | Contratos | Testes planejados | Status |
| --- | --- | --- | --- | --- |
| Backend | task_01 (client Open-Meteo), task_02 (mapeamentos WMO/cardeal), task_03 (endpoints, validação, `ProblemDetail`, log) | Produz `GET /api/cities` → `CityResponse[]` (0–5) e `GET /api/weather` → `WeatherResponse`; erros 400/502/504 em `application/problem+json` (TechSpec "Contrato entre camadas", ADR-001) | `OpenMeteoClientTest` (TST-001..TST-007), `WeatherServiceTest` (TST-008..TST-011, TST-014, TST-016), `WeatherControllerTest` (TST-012..TST-020, TST-051) | OK |
| Frontend | task_04 (shell, tokens, `WeatherApi`), task_05 (busca/escolha), task_06 (cartão/placeholder), task_07 (erros/retry), task_08 (localização) | Consome `City`/`Weather` (mesmos nomes de campo) por URL relativa `/api/*`; mapeia `ProblemDetail` por status/`detail` e a ausência de corpo como servidor inacessível (ADR-003) | `weather-api.spec.ts` (TST-022, TST-023), `weather-panel.spec.ts` (TST-021, TST-027..TST-038, TST-041..TST-050, TST-052), `app.spec.ts` (TST-021); QA manual TST-024..TST-026, TST-039, TST-040 | OK |
| Contrato entre camadas | task_03 (produtor) → task_04/task_05 (consumidores); dependência explícita task_05 → task_03 | Campos de `prompt_3.md` validados na task_02 (2.6) e na task_03 (3.2) | `WeatherControllerTest` (JSON do contrato) + `HttpTestingController` (URLs e parâmetros) | OK |

Ordem de execução sequencial (`sdd status`): task_01 → task_04 → task_02 →
task_03 → task_05 → task_06 → task_07 → task_08. Não há ciclos e cada
dependência existe antes de ser consumida.

## Validação SDD

- Comando: `sdd validate painel-clima`
- Resultado: `all tasks valid (8 tasks, 8 features)` antes e depois das
  correções. Verificações complementares: o `title` do frontmatter é igual ao
  primeiro H1 nas 8 tasks; há 52 `@SCN-*` únicos, sem duplicatas entre
  arquivos `.feature`; todo `SCN` aparece numa task e num `TST`.

## Perguntas ao usuário

Nenhuma bloqueante. Não bloqueantes:

1. A sensação térmica deve mesmo ser exibida arredondada para inteiro, como a
   temperatura (AUD-006)? → Sem resposta, mantém-se o arredondamento definido
   na BR-010, na TechSpec e no SCN-037 ("24°C" para 24.1).
2. No fechamento (10), o formato global de erro (`ProblemDetail` para
   404/405/500 em qualquer rota) e o `GET /healthcheck` devem migrar para um
   domínio próprio (ex.: `plataforma`), em vez de ficar no contrato `clima`
   (AUD-010, PRM-002, pergunta 1 do PRD)? → Sem resposta, ficam registrados no
   contrato `clima`.

## Conclusão

A especificação está consistente com `prompt_3.md` e com as regras de
`.agents/rules/`, e cobre todos os critérios de aceite da spec. A trilha
`large` é proporcional ao risco (dado de localização enviado a terceiro,
integração sem SLA, contrato público novo). O brief está completo e não traz
requisitos. O PRD tem objetivos mensuráveis e decisões de LGPD/licença
registradas. A TechSpec está alinhada ao PRD e confere com o código-base
(Spring Boot 4.0.6, Angular 21.2 zoneless, propriedades `spring.http.clients.*`
existentes).

O ciclo encontrou 13 achados, todos P2/P3 e nenhum P0/P1:

- 9 foram corrigidos diretamente na documentação. Os principais são a
  liberação dos indicadores de progresso quando uma ação pendente é
  substituída (AUD-002, com o novo SCN-052), o contraste no hover da lista
  (AUD-004) e o cenário que faltava para o RNF-002 (AUD-005, com o novo
  SCN-051).
- 4 foram aceitos com justificativa registrada.

Não restam marcadores `[A CONFIRMAR]`, `[AMBIGUIDADE]` ou `[CONFLITO]` abertos
no escopo. O `[A CONFIRMAR]` do brief, que está congelado, foi respondido no
PRD, na seção de rate limit e SLA da Open-Meteo.

Veredito: **PRONTO** para a execução (06). O `incremento.yaml` passa a
`status: especificado`. A evidência manual dos cenários `@MANUAL-ONLY`
(SCN-024, SCN-025, SCN-026, SCN-039, SCN-040) continua obrigatória no QA (08)
e na consolidação (10).
