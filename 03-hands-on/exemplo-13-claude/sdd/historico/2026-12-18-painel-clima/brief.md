# Brief: Painel de clima atual por cidade

## Identificação

- Incremento: painel-clima
- Origem do pedido: usuário, via spec `prompt_3.md` (raiz do projeto)
- Data: 2026-12-18
- Solicitação bruta: "Painel de clima atual por cidade" — ver `prompt_3.md`
  (persona, requisitos, contratos de API, critérios de aceite e restrições).

## Intenção em uma frase

Permitir que quem acessa o app consulte o clima atual de uma cidade (ou da
própria localização) em um painel, com os dados obtidos pelo backend a partir
da Open-Meteo.

## Classificação inicial

- Rigor inicial: large (fonte operacional vigente: `incremento.yaml`)
- Motivo do rigor: coordenadas do usuário (geolocalização) trafegam navegador →
  backend → terceiro (Open-Meteo), o que traz privacidade/LGPD; a entrega cobre
  múltiplas camadas (UI Angular SSR, API Spring Boot e integração externa sem
  SLA/rate limit confirmado), cria contrato público novo e substitui o
  placeholder do shell como primeira funcionalidade do produto.
- Tipo de entrega: feature
- Superfície esperada: UI / API / integração

## Leitura de contexto na triagem

- Contexto do projeto: Não existe (`sdd/contexto-projeto.md` ausente).
- Contratos vivos consultados: Nenhum contrato existente relacionado
  (`sdd/contratos/` inexistente).
- Evidências lidas: `prompt_3.md`; `AGENTS.md`; `.agents/rules/*.md`;
  `backend/pom.xml`; `backend/src/main/resources/application.properties`;
  `HealthCheckController.java`; `frontend/package.json`; `frontend/src/index.html`;
  `frontend/src/app/app.ts`, `app.html`, `app.spec.ts`, `app.config.ts`,
  `app.routes.server.ts`.
- Lacunas conhecidas no contrato vivo: não há contrato vivo algum; o
  comportamento existente (`GET /healthcheck` → "OK" e o shell Angular com
  placeholder) não está documentado em `sdd/contratos/`. Todo o comportamento
  desta entrega entra como `Comportamentos novos`.

## Capacidades candidatas (hipótese da triagem)

- clima: NOVO — Confiança: Alta

[Domínios com confiança Baixa exigem pergunta correspondente em "Perguntas para
o PRD responder". A lista confirmada vive no PRD, seção "Impacto no contrato
vivo"; o detalhe vive em `impacto-contratual/`. Não sincronize esta hipótese
depois.]

## Perguntas para o PRD responder

- Privacidade/LGPD: é preciso aviso ou consentimento antes de enviar as
  coordenadas do navegador ao backend e à Open-Meteo? O backend pode registrar
  coordenadas em log? → sem resposta, o tratamento de dado de localização fica
  indefinido e pode violar LGPD.
- Integração: qual o rate limit, SLA e termos de uso da Open-Meteo aplicáveis a
  este uso (`[A CONFIRMAR]`)? → sem resposta, não há base para dimensionar
  falhas 502/504 nem garantir uso permitido.
- Qual o papel de domínio de quem usa o painel (para histórias e cenários
  Gherkin, sem "usuário" genérico)? → sem resposta, os cenários ficam com papel
  indefinido.
- Quais métricas de sucesso do produto (a spec não define nenhuma)? → sem
  resposta, o PRD fica sem critério de sucesso mensurável.
- O comportamento atual não documentado (`GET /healthcheck` e shell) deve
  entrar no contrato vivo de algum domínio nesta entrega ou fica fora de
  escopo? → sem resposta, a lacuna de contrato vivo persiste.

## Decisões adiadas para TechSpec

- Estratégia de cancelamento de requisições concorrentes no frontend e
  modelagem dos estados do container.
- Detecção e tradução de timeouts (cadeia de causas da `ResourceAccessException`)
  e de JSON inválido/incompleto no client da Open-Meteo.
- Abordagem de testes sem chamar o serviço externo real (backend e frontend) e
  garantia de prerender sem acesso a APIs do navegador.
