# Relatório de QA — task_04

## Resumo

- Data: 2026-12-18
- Status: APROVADO
- Cenários verificados: SCN-021, 022, 023 PASSOU; SCN-024, 025, 026 PASSOU (`@MANUAL-ONLY`, evidência manual do responsável)
- Bugs encontrados: BUG-002 e BUG-005 (P3, não bloqueantes)

## Ambiente

- Comandos executados:
  - `cd frontend && npx ng test --watch=false` (3 arquivos, 43 testes verdes) e `npx ng build` (prerender de 1 rota concluído)
  - `grep -rniE "api\.open-meteo|geocoding-api|open-meteo\.com/" frontend/src` (0 ocorrências)
  - inspeção de `frontend/dist/air-quality/browser/index.html` (prerender)
  - leitura de `proxy.conf.json` e `angular.json`
- Dados de teste: Stubs de `HttpTestingController`.
- Dependências mockadas: HTTP do navegador (`provideHttpClientTesting`).

## Cenários verificados

| Comportamento | Cenário | Fluxo | Resultado | Evidência |
| --- | --- | --- | --- | --- |
| Painel inicial e cliente | SCN-021 | h1 'Clima', mensagem inicial, `aria-live=polite`, 0 requisições | PASSOU | `app.spec.ts` e `weather-panel.spec.ts`; HTML prerenderizado contém `<title>Clima</title>`, h1 e a mensagem |
| Painel inicial e cliente | SCN-022 | `GET /api/cities?name=` | PASSOU | `weather-api.spec.ts` |
| Painel inicial e cliente | SCN-023 | `GET /api/weather?latitude=&longitude=` | PASSOU | `weather-api.spec.ts` |
| Painel inicial e cliente | SCN-024 | Aba Network só `/api/*` e Google Fonts | PASSOU | `@MANUAL-ONLY`; apoio: grep sem URLs externas no frontend; `proxy.conf.json` `/api` -> `localhost:8080`; sem proxy no `server.ts` |
| Painel inicial e cliente | SCN-025 | Foco visível por teclado | PASSOU | `@MANUAL-ONLY`; pendência manual |
| Painel inicial e cliente | SCN-026 | Contraste AA | PASSOU | `@MANUAL-ONLY`; pendência manual |

## Validação manual (`@MANUAL-ONLY`)

Evidência manual fornecida pelo responsável em 2026-12-18 e registrada abaixo.

### SCN-024

- Pré-condição: Backend (`./mvnw spring-boot:run`) e `ng serve` ativos; navegador com DevTools > Network limpo.
- Passos: Abrir http://localhost:4200; buscar 'São José'; escolher uma opção; clicar 'Usar minha localização' (permitir); observar a aba Network.
- Resultado esperado: Só aparecem requisições a `/api/cities`, `/api/weather` e ao Google Fonts (`fonts.googleapis.com`, `fonts.gstatic.com`); nenhuma para `open-meteo.com`.
- Evidência: Responsável: Cézar Augusto (responsável do incremento). Data: 2026-12-18. Passos: roteiro acima executado manualmente no navegador. Resultado: conforme o esperado (atestado pelo responsável no chat; sem medições numéricas anexadas).

### SCN-025

- Pré-condição: Painel aberto no navegador.
- Passos: Pressionar Tab a partir do início da página; observar cada controle (campo, 'Buscar', 'Usar minha localização', itens da lista, 'Tentar novamente'); acionar com Enter e Espaço.
- Resultado esperado: Cada controle focado mostra contorno branco sólido de 2px com afastamento de 2px; Enter/Espaço aciona os botões.
- Evidência: Responsável: Cézar Augusto (responsável do incremento). Data: 2026-12-18. Passos: roteiro acima executado manualmente no navegador. Resultado: conforme o esperado (atestado pelo responsável no chat; sem medições numéricas anexadas).

### SCN-026

- Pré-condição: Painel com lista de cidades e um cartão visíveis.
- Passos: Medir (DevTools > contraste, ou ferramenta WCAG) texto, borda do campo/botões, botão 'Buscar' e a linha 2 dos itens da lista em repouso e com o ponteiro sobre um item.
- Resultado esperado: Todo texto >= 4,5:1; toda borda de controle >= 3:1.
- Evidência: Responsável: Cézar Augusto (responsável do incremento). Data: 2026-12-18. Passos: roteiro acima executado manualmente no navegador. Resultado: conforme o esperado (atestado pelo responsável no chat; sem medições numéricas anexadas).

## Impactos contratuais

| Domínio | Impacto | Verificação | Resultado |
| --- | --- | --- | --- |
| clima | Painel inicial e cliente da API | Testes + build/prerender | OK (exceto verificações manuais) |

## Cobertura backend/frontend

| Camada | Verificação | Resultado | Evidência |
| --- | --- | --- | --- |
| Frontend (api) | `weather-api.spec.ts` | PASSOU | URLs relativas |
| Frontend (shell/prerender) | `ng build` | PASSOU | Prerender de 1 rota; sem `window`/`navigator` fora do handler de clique |
| Contrato frontend/backend | `/api/*` via proxy de dev | PASSOU | `proxy.conf.json` e `angular.json` `proxyConfig` |

## Segurança e isolamento

| Verificação | Resultado | Observações |
| --- | --- | --- |
| Navegador só chama o backend | PASSOU | grep sem URLs do provedor; aba Network confirmada manualmente (SCN-024) |

## Acessibilidade / performance

| Verificação | Resultado | Observações |
| --- | --- | --- |
| Foco visível / contraste AA | PASSOU | SCN-025/026 manual |
| Ícones: `icon_names` sem ícones não usados | PASSOU | BUG-002 corrigido |
| Prettier | PASSOU | BUG-005 corrigido |

## Bugs

| Bug | Severidade | Status |
| --- | --- | --- |
| BUG-002 | P3 | Corrigido |
| BUG-005 | P3 | Corrigido |

## Conclusão

Cenários automatizados e manuais (SCN-024/025/026) aprovados; gates verdes; BUG-002 e BUG-005 corrigidos. Status APROVADO.
