# Estrutura de pastas e nomes

## Projeto
- Monorepo: `backend/` (Spring Boot 4.0.6, Java 25) e `frontend/` (Angular 21, SSR, Tailwind 4).
- Nunca renomear o pacote base `com.cezar.dev.airquality` nem o projeto `air-quality`.
- Não mover o `HealthCheckController` (`com.cezar.dev.airquality.controllers`).
- Use nos arquivos gerados os nomes exatos definidos na spec da funcionalidade (classes, componentes, seletores, arquivos, tokens).

## Backend
- Tudo de uma funcionalidade fica no pacote `com.cezar.dev.airquality.<funcionalidade>` (projeto `backend`): controller, service, client, enums, records, exceções e exception handler.

## Frontend
- Tudo de uma funcionalidade fica em `frontend/src/app/<funcionalidade>/`.
- Arquivos sem sufixo `.component`/`.service`, no padrão do `app.ts` existente:
  - componente `NomeComponente` (classe sem sufixo `Component`) → `nome-componente.ts` + `nome-componente.html`, seletor `app-nome-componente`;
  - serviço HTTP `<Funcionalidade>Api` → `<funcionalidade>-api.ts`;
  - modelos (interfaces) → `<funcionalidade>.models.ts`.
- `proxy.conf.json` fica na raiz de `frontend/` (ver `integration.md`).
