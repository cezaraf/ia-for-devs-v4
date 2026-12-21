# Restrições do projeto

- Siga estritamente a spec da funcionalidade; não adicione nada fora dela.
- NÃO adicionar dependências Maven ou npm (inclusive Angular Material, bibliotecas de ícones ou `@fontsource`); fonte e ícones só pelos links do Google Fonts de `design-system.md`.
- NÃO fazer, salvo pedido explícito na spec: cache, banco, autenticação, i18n, novas rotas, retry automático, configuração CORS ou proxy no `server.ts`.
- NUNCA quebrar `GET /healthcheck` nem renomear o pacote `com.cezar.dev.airquality` / projeto `air-quality`.
- NUNCA expor stack trace, mensagem de exceção ou corpo do serviço externo nas respostas de erro.
- NUNCA acessar `window`/`navigator` fora do navegador (quebra o prerender).
- NUNCA usar cor, tamanho, fonte, sombra ou raio fora dos tokens de `design-system.md`.
