---
status: completed
title: "Task 8.0: Clima da localização atual"
type: frontend
complexity: medium
dependencies:
  - task_06
---

# Task 8.0: Clima da localização atual

## Feature atendida

- FEAT-003: Clima da localização atual

## Impacto contratual relacionado

- Domínio: clima
- Impacto: `sdd/incrementos/painel-clima/impacto-contratual/clima/contrato.md`
- Tipo de impacto: NOVO

## Camada e integração

- Tipo: `frontend`
- Backend afetado: Não se aplica (consome `GET /api/weather` da task_03)
- Frontend afetado: `WeatherPanel` (`onLocate`, estado paralelo `locating`,
  `geoMessage`, descarte por `seq`), `CitySearch` (texto "Localizando…"),
  `WeatherCard` (ramo "Sua localização" + coordenadas)
- Contrato entre camadas: `/api/weather` com coordenadas do navegador

## Arquivo Gherkin relacionado

- `feature/008__task.feature`

## Visão geral

Com um clique, o Visitante do painel vê o clima de onde está, com mensagens
claras quando a localização é negada ou indisponível.

## Requisitos cobertos

- RF-005
- RNF-002, RNF-009
- Comportamento: Clima da localização atual

## Regras de negócio cobertas

- BR-010: Coordenadas de "Sua localização" com 2 casas decimais.
- BR-011: Posição obsoleta não sobrescreve ação mais recente.
- BR-015: Localização só no clique, opções fixas, mensagens de negada/indisponível em texto secundário.

## Cenários BDD cobertos

- SCN-046: Permissão concedida
- SCN-047: Botão indica a localização em andamento
- SCN-048: Permissão negada
- SCN-049: Localização indisponível
- SCN-050: Posição que chega depois de uma busca é descartada

## Dependências

- task_06

## Subtasks

- [x] 8.1 Implementar `onLocate()` com checagem `'geolocation' in navigator` só dentro do handler de clique e as opções da spec
- [x] 8.2 Exibir "Sua localização" + coordenadas (`toFixed(2)`) no `WeatherCard` quando `city` for nulo
- [x] 8.3 Tratar `PERMISSION_DENIED`, indisponível, timeout e ausência de suporte com `geoMessage` em `text-text-muted`; descartar posição tardia por `seq` (ADR-004), liberando `locating` em todo callback e limpando `geoMessage` a cada nova ação (TechSpec, AUD-002)
- [x] 8.4 Citar os `SCN-*` no nome dos testes (`it('SCN-0NN …')`), sem runner BDD (ADR-005)
- [x] 8.5 Implementar em `weather-panel.spec.ts` os testes com `navigator.geolocation` substituído por stub
- [x] 8.6 Validar o prerender (`npx ng build`) sem acesso a `navigator` fora do handler e o consumo de `/api/weather`

## Detalhes de implementação

Consultar `techspec.md` (Frontend → `WeatherPanel` geolocalização,
`WeatherCard`) e ADR-004. Nenhum log ou armazenamento de coordenadas.

## Critérios de sucesso

- SCN-046 a SCN-050 verdes.
- `cd frontend && npx ng test --watch=false` e `npx ng build` (com prerender) verdes.

## Testes planejados

- TST-046: `weather-panel.spec.ts` — SCN-046, posição concedida → `/api/weather` e "Sua localização" + "-27.62, -48.63".
- TST-047: `weather-panel.spec.ts` — SCN-047, "Localizando…", botão desabilitado e opções da spec.
- TST-048: `weather-panel.spec.ts` — SCN-048, negada → mensagem sem `role="alert"` e busca habilitada; ao buscar em seguida, a mensagem deixa de ser exibida (TechSpec, AUD-002).
- TST-049: `weather-panel.spec.ts` — SCN-049, indisponível, timeout e sem suporte.
- TST-050: `weather-panel.spec.ts` — SCN-050, posição tardia ignorada e botão de localização reabilitado.

## Fora de escopo

- Geocodificação reversa (nome da cidade pela posição); aviso de privacidade próprio.
