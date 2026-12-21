# Frontend (Angular 21, SSR/prerender)

## Padrões de componente
- Componentes standalone com `ChangeDetectionStrategy.OnPush`.
- Estado com `signal`/`computed`; entradas e saídas com `input()`/`output()`; dependências com `inject()`.
- Control flow `@if`/`@for`; `@for` sempre com `track` por id estável (ex.: `track city.id`).
- Formulários com Reactive Forms de `@angular/forms`.
- Nomes de `output()` nunca iguais a eventos nativos do DOM (como `search`); use nomes de domínio (ex.: `searchSubmitted`, `locateRequested`, `citySelected`, `retryRequested`).
- Prettier do projeto (`frontend/.prettierrc`): `singleQuote`, `printWidth: 100`.

## Container × apresentacionais
- Um único componente container por funcionalidade chama o serviço `<Funcionalidade>Api` e guarda o estado.
- Os demais componentes são apresentacionais: só `input()`/`output()`, sem HTTP.
- `<Funcionalidade>Api` é o único ponto de HTTP, sempre em URL relativa `/api/...` (ver `integration.md`).

## Requisições concorrentes
- Uma nova busca/seleção cancela a requisição anterior; resposta antiga nunca sobrescreve a mais nova.

## SSR / prerender
- Rota `**` em `RenderMode.Prerender` (`app.routes.server.ts`); `npx ng build` precisa concluir o prerender.
- Nenhum acesso a `window`/`navigator` na inicialização de componentes/serviços. Nunca acessar `window`/`navigator` fora do navegador.
- APIs do navegador (ex.: geolocalização) só dentro de handlers de clique (que só existem no navegador) e com checagem de suporte (ex.: `'geolocation' in navigator`).
- Nenhuma chamada HTTP durante a renderização inicial.

## Shell da aplicação
- `app.html`: substituir somente o bloco placeholder do Angular pelo componente container da funcionalidade, mantendo `<router-outlet />`.
- `index.html`: `lang="pt-BR"`, `<title>` definido na spec e os links de fonte/ícones de `design-system.md`.
