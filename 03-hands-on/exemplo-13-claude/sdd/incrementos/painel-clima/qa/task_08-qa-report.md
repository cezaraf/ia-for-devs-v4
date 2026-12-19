# Relatório de QA — task_08

## Resumo

- Data: 2026-12-18
- Status: APROVADO
- Motivo (se REPROVADO): n/a
- Cenários verificados: SCN-046..SCN-050 PASSOU (5/5); BUG-001 e BUG-002 permanecem corrigidos (reexecução após REVIEW-006/007 no backend)
- Bugs encontrados: nenhum novo (BUG-001 e BUG-002 verificados como corrigidos)

## Ambiente

- Comandos executados:
  - `cd backend && ./mvnw test` -> 122 testes (soma dos relatórios surefire), 0 falhas, BUILD SUCCESS
  - `cd frontend && npx ng test --watch=false` -> 3 arquivos, 45 testes verdes
  - `cd frontend && npx ng build` -> concluído, "Prerendered 1 static route"
  - `cd frontend && npx prettier --check src/app src/index.html` -> sem avisos
  - `cd backend && ./mvnw spring-boot:run` (localhost) + `curl localhost:8080/healthcheck` -> "OK" (HTTP 200); processo encerrado em seguida
  - backend local: `GET /api/weather` com latitude de 40 dígitos -> 400 `application/problem+json` com detail do service (REVIEW-006); `GET /nao-existe` -> 404 com detail fixo 'Recurso não encontrado.' (REVIEW-007); processo encerrado
  - inspeção de `weather-panel.ts`, `weather-panel.html`, `index.html`
- Dados de teste: posição -27.6153/-48.6318 (stub); cidade 'Reykjavik' (stub).
- Dependências mockadas: `navigator.geolocation` e HTTP (nenhum serviço externo real).

## Cenários verificados

| Comportamento | Cenário | Fluxo | Resultado | Evidência |
| --- | --- | --- | --- | --- |
| Clima da localização atual | SCN-046 | Permissão concedida -> clima com 'Sua localização' e '-27.62, -48.63' | PASSOU | `weather-panel.spec.ts:473` |
| Clima da localização atual | SCN-047 | 'Localizando…', botão desabilitado, opções da spec | PASSOU | `weather-panel.spec.ts:495` |
| Clima da localização atual | SCN-048 | Negada -> mensagem sem `role=alert`, busca disponível, mensagem some na nova ação | PASSOU | `weather-panel.spec.ts:502` |
| Clima da localização atual | SCN-049 | Indisponível/timeout/sem suporte -> 'Não foi possível obter sua localização.' | PASSOU | `weather-panel.spec.ts:524,533` |
| Clima da localização atual | SCN-050 | Posição tardia descartada; botão reabilitado | PASSOU | `weather-panel.spec.ts:541` |
| Clima da localização atual | (sem SCN) clima pendente + localizar + negar/falhar | Skeleton não permanece (BUG-001) | PASSOU | `weather-panel.ts` `geoFail()` volta `view` de `loading` para `idle`; teste `BUG-001 ...` (`spec:554`) verde |
| Clima da localização atual | (a11y, BUG-002) | Mensagem de localização dentro de `aria-live` | PASSOU | `weather-panel.html`: `<p>` de `geoMessage` dentro de `<section aria-live="polite">`; teste `BUG-002 ...` (`spec:580`) verde |

## Impactos contratuais

| Domínio | Impacto | Verificação | Resultado |
| --- | --- | --- | --- |
| clima | Clima da localização atual (e 'conteúdo anterior mantido') | Testes SCN-046..050 + regressões BUG-001/002 | PASSOU |

## Cobertura backend/frontend

| Camada | Verificação | Resultado | Evidência |
| --- | --- | --- | --- |
| Frontend (geolocalização) | `weather-panel.spec.ts` (45 testes do frontend) | PASSOU | `ng test` verde |
| Backend | `./mvnw test` | PASSOU | 0 falhas; REVIEW-006/007 verificados por curl local |
| Integração frontend↔backend | Frontend usa `/api/weather` via proxy; 400 mantém detail do service (exibido pelo frontend) e 4xx de infraestrutura têm detail fixo | PASSOU | curl local + `weather-panel.spec.ts` verde |
| Prerender | `ng build` | PASSOU | `navigator` só em `onLocate()` (clique) |
| Healthcheck | `GET /healthcheck` local | PASSOU | "OK" |

## Segurança e isolamento

| Verificação | Resultado | Observações |
| --- | --- | --- |
| `navigator` fora do navegador/prerender | PASSOU | Acesso só em `onLocate()` |
| Descarte de posição tardia | PASSOU | SCN-050 |
| Serviços externos reais | PASSOU | Testes só com mocks/stubs; execução só em localhost |

## Acessibilidade / performance

| Verificação | Resultado | Observações |
| --- | --- | --- |
| Mensagem de localização na região `aria-live="polite"` (sem `role="alert"`) | PASSOU | BUG-002 corrigido |
| `icon_names` só com ícones usados | PASSOU | `index.html` contém air, bedtime, cloud, error, foggy, humidity_percentage, partly_cloudy_day, partly_cloudy_night, rainy, refresh, sunny, thermostat, thunderstorm, weather_mix, weather_snowy; `my_location` e `search` removidos (não usados em `src/app`). Os ícones de condição vêm do backend (enum) |
| Skeleton não fica preso com `aria-busy` | PASSOU | BUG-001 corrigido |

## Bugs

| Bug | Severidade | Status |
| --- | --- | --- |
| BUG-001 | P2 | Corrigido (verificado no QA) |
| BUG-002 | P3 | Corrigido (verificado no QA) |

## Conclusão

SCN-046..050 passam, BUG-001 (skeleton preso) e BUG-002 (mensagem fora da região viva; `icon_names`) estão corrigidos com evidência de código e teste de regressão, os gates estão verdes (backend 122 testes sem falhas, frontend 45, build com prerender, healthcheck "OK") e não há bug novo. Não há cenário `@MANUAL-ONLY` na task_08. APROVADO.
