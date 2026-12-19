---
status: completed
title: "Task 5.0: Busca e escolha de cidade no painel"
type: frontend
complexity: high
dependencies:
  - task_03
  - task_04
---

# Task 5.0: Busca e escolha de cidade no painel

## Feature atendida

- FEAT-001: Busca e escolha de cidade

## Impacto contratual relacionado

- Domínio: clima
- Impacto: `sdd/incrementos/painel-clima/impacto-contratual/clima/contrato.md`
- Tipo de impacto: NOVO

## Camada e integração

- Tipo: `frontend`
- Backend afetado: Não se aplica (consome `GET /api/cities` e `GET /api/weather` da task_03)
- Frontend afetado: `CitySearch` (`city-search.ts/.html`), `CityResultList`
  (`city-result-list.ts/.html`), `WeatherPanel` (estados `searching`,
  `choosing`, `empty`, `loading`, concorrência e disparo de `loadWeather`)
- Contrato entre camadas: `City[]` de `/api/cities`; chamada a `/api/weather`
  com as coordenadas do candidato

## Arquivo Gherkin relacionado

- `feature/005__task.feature`

## Visão geral

O Visitante do painel busca pelo nome, vê erro inline em termo inválido,
escolhe entre homônimos e dispara o carregamento do clima da cidade certa;
a renderização do clima vem na task_06.

## Requisitos cobertos

- RF-001, RF-002, RF-003, RF-006
- RNF-005
- Comportamento: Busca e escolha de cidade no painel

## Regras de negócio cobertas

- BR-001: Termo com ao menos 2 caracteres após trim; inválido mostra "Digite ao menos 2 caracteres." sem requisição.
- BR-004: Linha 2 "município — estado, país" omitindo município nulo/igual ao nome e partes nulas.
- BR-005: 1 cidade carrega direto; mais de 1 exige escolha; 0 mostra mensagem neutra com dica.
- BR-011: Resultado da ação mais recente prevalece.

## Cenários BDD cobertos

- SCN-027: Termo inválido não gera requisição
- SCN-028: Enter no campo envia o termo aparado
- SCN-029: Uma cidade carrega o clima direto
- SCN-030: Homônimos exibem a lista sem carregar o clima
- SCN-031: Escolha na lista carrega o clima da opção escolhida
- SCN-032: Nenhuma cidade encontrada
- SCN-033: Linha 2 do candidato
- SCN-034: Botão "Buscar" ocupado durante a busca
- SCN-035: Busca mais recente vence
- SCN-052: Escolha na lista durante uma busca pendente libera o botão "Buscar"

## Dependências

- task_03
- task_04

## Subtasks

- [x] 5.1 Implementar `CitySearch` (Reactive Forms, label "Cidade", `type="search"`, `maxlength=100`, `autocomplete="off"`, erro inline, botões "Buscar" e "Usar minha localização" só emitindo `searchSubmitted`/`locateRequested`) e `CityResultList` (`citySelected`, `track city.id`, linha 2 em `text-text-muted` com `group-hover:text-text` para manter 4,5:1 no hover — TechSpec, AUD-004)
- [x] 5.2 Implementar no `WeatherPanel` os estados `searching`, `choosing`, `empty` e `loading` e o disparo de `/api/weather` pelas coordenadas do candidato
- [x] 5.3 Aplicar concorrência por `Subscription` pendente + `seq` (ADR-004) e `aria-busy` no "Buscar", liberando `searching` também quando a busca é cancelada por ação mais nova (TechSpec, AUD-002)
- [x] 5.4 Citar os `SCN-*` no nome dos testes (`it('SCN-0NN …')`), sem runner BDD (ADR-005)
- [x] 5.5 Implementar em `weather-panel.spec.ts` os testes de validação, resolução 1/>1/0, linha 2 e estado ocupado
- [x] 5.6 Implementar em `weather-panel.spec.ts` (`HttpTestingController`) o cancelamento da busca anterior e os parâmetros enviados
- [x] 5.7 Validar estados de UI, `aria-invalid`/`aria-describedby`, região `aria-live="polite"` e consumo do contrato `/api/cities`

## Detalhes de implementação

Consultar `techspec.md` (Frontend → `WeatherPanel`, `CitySearch`,
`CityResultList`) e ADR-004. Nomes de `output()` de domínio (nunca `search`).

## Critérios de sucesso

- Cenários SCN-027 a SCN-035 e SCN-052 verdes.
- Nenhuma requisição em termo inválido; nenhuma chamada a `/api/weather` antes da escolha com mais de 1 candidato.
- `cd frontend && npx ng test --watch=false` e `npx ng build` verdes.

## Testes planejados

- TST-027: `weather-panel.spec.ts` — SCN-027, vazio/espaços/1 caractere sem requisição.
- TST-028: `weather-panel.spec.ts` — SCN-028, submit por Enter com termo aparado.
- TST-029: `weather-panel.spec.ts` — SCN-029, 1 resultado → `/api/weather` com coordenadas.
- TST-030: `weather-panel.spec.ts` — SCN-030, 2 resultados → lista, sem `/api/weather`.
- TST-031: `weather-panel.spec.ts` — SCN-031, escolha → `/api/weather` da opção.
- TST-032: `weather-panel.spec.ts` — SCN-032, `[]` → mensagem e dica sem `role="alert"`.
- TST-033: `weather-panel.spec.ts` — SCN-033, formatos da linha 2.
- TST-034: `weather-panel.spec.ts` — SCN-034, "Buscar" desabilitado com `aria-busy` e conteúdo mantido.
- TST-035: `weather-panel.spec.ts` — SCN-035, primeira requisição `cancelled`, "Buscar" ocupado até a segunda responder e só o último resultado exibido.
- TST-052: `weather-panel.spec.ts` — SCN-052, escolha durante busca pendente cancela a busca, chama `/api/weather` da opção e reabilita "Buscar".

## Fora de escopo

- Cartão e placeholder de clima (task_06); componente de erro (task_07);
  geolocalização (task_08); histórico e favoritos.
