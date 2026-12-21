# Regras do projeto

Antes de implementar qualquer funcionalidade, leia e siga todas as regras em `.agents/rules/`.

**Passo obrigatório:** se o conteúdo dessas regras ainda não estiver no seu contexto (ex.: Codex, que carrega só este arquivo), leia todos os arquivos (`cat .agents/rules/*.md`) antes de planejar ou editar qualquer coisa. Claude Code (`.claude/rules/`), Grok Build/Cursor (`.claude/rules/`) e OpenCode (`opencode.json` → `instructions`) já carregam as regras automaticamente.

- `.agents/rules/folder-structures.md` — pacotes, pastas e nomes de arquivos.
- `.agents/rules/backend.md` — Spring Boot: camadas, records, validação, configuração.
- `.agents/rules/integration.md` — fluxo de dados, proxy, `RestClient`, falhas upstream.
- `.agents/rules/error-handling.md` — `ProblemDetail`, status e mensagens de erro na UI.
- `.agents/rules/frontend.md` — Angular: padrões, container × apresentacionais, SSR/prerender.
- `.agents/rules/design-system.md` — tokens, tipografia, dimensões e layout.
- `.agents/rules/accessibility.md` — foco, contraste, ARIA, teclado.
- `.agents/rules/testing.md` — testes e definição de pronto.
- `.agents/rules/constraints.md` — dependências, escopo e invariantes.

A spec da funcionalidade (prompt) define só o que é específico dela; em conflito, a spec prevalece.
