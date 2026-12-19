---
name: cz-revisar-implementacao
description: "SDD 07 — Revisar implementação: bugs, contratos, severidade P0-P3. Use somente quando o usuário invocar explicitamente esta etapa do fluxo SDD."
---

Execute uma etapa de verificação do fluxo SDD (Spec-Driven Development).

Esta etapa deve rodar em **contexto isolado**, sem herdar o viés da sessão que
especificou ou implementou:
- Delegue ao subagente registrado `cz-revisor-implementacao` (`invoke_subagent` no Antigravity;
  subagent `cz-revisor-implementacao` em `.codex/agents/cz-revisor-implementacao.toml` no Codex).
- Passe ao subagente **apenas os argumentos literais do usuário e o slug** —
  nenhum resumo, justificativa ou opinião da sessão atual.
- Se subagentes não estiverem disponíveis no ambiente atual, execute esta etapa
  na sessão atual e registre no topo do relatório:
  `Isolamento: não aplicado ([motivo])`.

No contexto isolado:
1. Leia as regras compartilhadas em `sdd/prompts/_comum.md`.
2. Leia o prompt canônico em `sdd/prompts/07-revisar-implementacao.md` e execute-o à risca.
3. Considere os argumentos do usuário abaixo (slug do incremento, contexto,
   caminhos); se faltar informação essencial, registre a lacuna no resultado em
   vez de supor.
4. Devolva exatamente os artefatos e relatórios exigidos pelo prompt canônico.

Argumentos do usuário: o texto que acompanha a invocação desta skill na mensagem do usuário.
