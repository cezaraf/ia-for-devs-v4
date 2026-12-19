# Bugs — painel-clima

## BUG-001 — Skeleton fica preso quando "Usar minha localização" falha durante um clima pendente

- Severidade: P2
- Task relacionada: task_08 (afeta o fluxo de task_05/task_06)
- Cenário relacionado: nenhum SCN direto (comportamento "Clima da localização atual" e "manter conteúdo anterior"); mesma causa de REVIEW-001
- Ambiente: frontend (Vitest/jsdom com `navigator.geolocation` stubado); código em `frontend/src/app/weather/weather-panel.ts` (`onLocate`/`next`)
- Passos para reproduzir:
  1. Buscar uma cidade que devolva 1 resultado; deixar `/api/weather` pendente (skeleton visível).
  2. Clicar "Usar minha localização".
  3. Fazer o navegador negar a permissão (ou falhar/estourar timeout/sem suporte).
- Resultado esperado: o skeleton não permanece; conteúdo anterior mantido ou estado terminal, com a mensagem de localização e a busca disponíveis.
- Resultado observado: `onLocate()` cancela o clima pendente via `next()` sem restaurar `view`; só `geoMessage` é definida e `app-weather-skeleton` (`aria-busy`) permanece indefinidamente.
- Evidência: spec temporário (removido após o teste) falhou em `expect(app-weather-skeleton).toBeNull()` após a negação; confirma REVIEW-001 (não corrigida).
- Status: Corrigido
- Causa raiz: `weather-panel.ts`: `onLocate` cancelava o clima pendente sem restaurar `view`.
- Correção aplicada: novo `geoFail()` volta `view` de `loading` para `idle` quando a localização falha.
- Impacto contratual atualizado: não
- Testes de regressão: `BUG-001 localização negada durante clima pendente...` (falha sem a correção)
- Validação: `./mvnw test` (119 verdes), `ng test` (45 verdes), `ng build`, `prettier --check`


## BUG-002 — Mensagem de localização fora da região viva e ícones sem uso em `icon_names`

- Severidade: P3
- Task relacionada: task_08 / task_04
- Cenário relacionado: SCN-048 (a11y), design-system (REVIEW-003)
- Ambiente: `frontend/src/app/weather/weather-panel.html:11-13`, `frontend/src/index.html:12`
- Passos para reproduzir: inspecionar o template (o `<p>` de `geoMessage` fica fora de `<section aria-live="polite">`) e `icon_names` (contém `my_location` e `search`, sem uso em `src/app`).
- Resultado esperado: mensagem anunciada por leitor de tela (sem `role="alert"`); `icon_names` só com ícones usados.
- Resultado observado: mensagem fora da região viva; 2 ícones não usados.
- Evidência: leitura do código; `grep -rn "my_location\|>search<" frontend/src/app` sem resultados.
- Status: Corrigido
- Causa raiz: mensagem fora da região viva; ícones não usados.
- Correção aplicada: `<p>` movido para dentro de `<section aria-live>`; `my_location` e `search` removidos de `icon_names`.
- Impacto contratual atualizado: não
- Testes de regressão: `BUG-002 mensagem de localização fica dentro da região aria-live`
- Validação: `./mvnw test` (119 verdes), `ng test` (45 verdes), `ng build`, `prettier --check`


## BUG-003 — Dados fora do esperado viram 500 ou passam na validação (backend)

- Severidade: P3
- Task relacionada: task_02 / task_03
- Cenário relacionado: nenhum SCN (REVIEW-004; BR-014)
- Ambiente: `backend/.../weather/WeatherService.java` (`toCardinal`, `parse`)
- Passos para reproduzir: (a) provedor devolvendo `wind_direction_10m` negativo, ex.: -50 -> `Math.round(-50/45) % 8 = -1` -> `ArrayIndexOutOfBoundsException` -> 500; (b) `GET /api/weather?latitude=10d&longitude=0` -> `Double.parseDouble("10d")` aceita.
- Resultado esperado: (a) 502 "Serviço de clima indisponível."; (b) 400 de coordenadas.
- Resultado observado: (a) 500 "Erro interno do servidor."; (b) aceito.
- Evidência: leitura do código (não reproduzido via HTTP: depende de dado do provedor / não executado para (b)).
- Status: Corrigido
- Causa raiz: `toCardinal` sem validar graus; `parseDouble` aceita sufixos.
- Correção aplicada: `toResponse` lança `UpstreamUnavailableException` (502) se direção fora de 0..360; `parse` valida por regex numérica.
- Impacto contratual atualizado: não
- Testes de regressão: `WeatherServiceTest.invalidWindDirection`; SCN-016 com `10d` e `0x1p2`
- Validação: `./mvnw test` (119 verdes), `ng test` (45 verdes), `ng build`, `prettier --check`


## BUG-004 — `detail` do 404 expõe a mensagem da exceção do Spring

- Severidade: P3
- Task relacionada: task_03
- Cenário relacionado: SCN-019
- Ambiente: backend local, `GET /api/inexistente`
- Passos para reproduzir: `curl -s localhost:8080/api/inexistente`
- Resultado esperado: `application/problem+json` com `detail` fixo em pt-BR, sem mensagem de exceção (`error-handling.md`: nunca expor mensagem de exceção).
- Resultado observado: 404 `application/problem+json` com `detail` "No static resource api/inexistente." (texto padrão do Spring, em inglês).
- Evidência: resposta do curl na sessão de QA. O SCN-019 só exige 404 `problem+json`, por isso passou.
- Status: Corrigido
- Causa raiz: 404 caía no handler padrão do Spring com a mensagem da exceção.
- Correção aplicada: `WeatherExceptionHandler` sobrescreve `handleNoResourceFoundException` com detail fixo pt-BR.
- Impacto contratual atualizado: não
- Testes de regressão: `WeatherControllerTest.notFound` (detail 'Recurso não encontrado.')
- Validação: `./mvnw test` (119 verdes), `ng test` (45 verdes), `ng build`, `prettier --check`


## BUG-005 — Prettier falha em 6 arquivos do frontend

- Severidade: P3
- Task relacionada: task_04 / task_05
- Cenário relacionado: nenhum (REVIEW-005; `frontend.md`)
- Ambiente: `cd frontend && npx prettier --check src/app src/index.html`
- Passos para reproduzir: rodar o comando acima.
- Resultado esperado: sem avisos.
- Resultado observado: avisos em `app.config.server.ts`, `app.config.ts`, `app.routes.server.ts`, `weather-panel.spec.ts`, `weather-skeleton.html`, `index.html`. Também: `tasks/INDEX.md` marca task_08 como `pending` (REVIEW-002).
- Evidência: saída do Prettier.
- Status: Corrigido
- Causa raiz: arquivos sem Prettier; INDEX com task_08 pending.
- Correção aplicada: `prettier --write`; INDEX task_08 -> completed.
- Impacto contratual atualizado: não
- Testes de regressão: `prettier --check` sem avisos
- Validação: `./mvnw test` (119 verdes), `ng test` (45 verdes), `ng build`, `prettier --check`

