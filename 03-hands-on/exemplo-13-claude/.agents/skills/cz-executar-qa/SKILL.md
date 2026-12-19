---
name: cz-executar-qa
description: "SDD 08 — QA como consumidor do sistema; relatório e bugs. Use somente quando o usuário invocar explicitamente esta etapa do fluxo SDD."
---

Execute uma etapa de verificação do fluxo SDD (Spec-Driven Development).

Esta etapa deve rodar em **contexto isolado**, sem herdar o viés da sessão que
especificou ou implementou:
- Delegue ao subagente registrado `cz-qa` (`invoke_subagent` no Antigravity;
  subagent `cz-qa` em `.codex/agents/cz-qa.toml` no Codex).
- Passe ao subagente **apenas os argumentos literais do usuário e o slug** —
  nenhum resumo, justificativa ou opinião da sessão atual.
- Se subagentes não estiverem disponíveis no ambiente atual, execute esta etapa
  na sessão atual e registre no topo do relatório:
  `Isolamento: não aplicado ([motivo])`.

No contexto isolado:
1. Leia as regras compartilhadas em `sdd/prompts/_comum.md`.
2. Leia o prompt canônico em `sdd/prompts/08-executar-qa.md` e execute-o à risca.
3. Considere os argumentos do usuário abaixo (slug do incremento, contexto,
   caminhos); se faltar informação essencial, registre a lacuna no resultado em
   vez de supor.
4. Devolva exatamente os artefatos e relatórios exigidos pelo prompt canônico.

Argumentos do usuário: o texto que acompanha a invocação desta skill na mensagem do usuário.
