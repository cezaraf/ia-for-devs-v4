# ADR-004 — Concorrência de requisições no `WeatherPanel`

- Status: Aceito
- Data: 2026-12-18
- Incremento: painel-clima
- Critério: (a) escolha entre alternativas de padrão

## Contexto

Nova busca/seleção cancela a anterior e resposta antiga nunca sobrescreve a mais
nova (`frontend.md`, BR-011). Busca, escolha e geolocalização disparam requisições
diferentes; a posição do navegador chega por callback, fora de qualquer
`Observable`.

## Decisão

- O container guarda uma única `Subscription` pendente; toda nova requisição
  (busca ou clima) chama `unsubscribe()` antes de assinar a nova — o
  `HttpClient` com `withFetch()` aborta a chamada anterior.
- Contador `seq` incrementado em `onSearch`, `onSelect` e `onLocate`; o callback
  de `getCurrentPosition` só carrega o clima se o seu `seq` ainda é o atual.
- `DestroyRef.onDestroy` cancela a pendente.

## Alternativas consideradas

- `Subject` + `switchMap`: mesmo efeito para HTTP, mais código, e não cobre o
  callback de geolocalização sem embrulhá-lo num `Observable`.
- `httpResource`/`rxResource`: modelo reativo por parâmetro, pouco natural para
  ações imperativas com "Tentar novamente" e dois endpoints encadeados.

## Consequências

- Uma ação do visitante sempre vence as anteriores, inclusive posição tardia.
- Testes verificam `cancelled` na requisição antiga e descarte de posição tardia.

## Complemento (auditoria 04, AUD-002, 2026-12-18)

- `seq` também é incrementado em `onRetry` ("Tentar novamente" é uma ação nova).
- `searching` volta a `false` quando a busca termina, falha ou é cancelada por
  ação mais nova, com guarda de `seq` no `finalize` (o `finalize` roda também
  no `unsubscribe()`); `locating` volta a `false` em todo callback de posição,
  inclusive na posição obsoleta descartada.
- `geoMessage` é limpo a cada nova ação. Detalhes em `techspec.md`
  (`WeatherPanel`) e nos cenários SCN-035, SCN-050 e SCN-052.
