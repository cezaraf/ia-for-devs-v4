# Design system (tema único escuro, derivado do DESIGN.md)

## Repetibilidade (geração determinística)
- Use exatamente os valores deste arquivo; não inventar cor, tamanho, espaçamento, sombra, raio ou fonte fora dos tokens.
- Expor todos os tokens (cor, raio, sombra, fonte) como variáveis — nunca hardcoded dentro dos componentes.
- Tokens declarados uma única vez em `frontend/src/styles.css` via `@theme` do Tailwind 4. Componentes usam só utilitários desses tokens — proibido valor arbitrário (`text-[13px]`, `bg-[#123]`).
- Nenhuma biblioteca de UI, ícones ou fontes além das listadas aqui.

## Paleta
| Token | Valor | Uso |
|---|---|---|
| `--color-bg` | `#000000` | fundo da página e do input |
| `--color-surface` | `#202020` | superfície (cards, itens de lista, hover do ghost) |
| `--color-surface-raised` | `#494949` | superfície elevada, hover de item de lista, blocos do skeleton |
| `--color-text` | `#FFFFFF` | texto |
| `--color-text-muted` | `#969696` | texto secundário |
| `--color-border` | `#7D7D7D` | borda de input |
| `--color-border-ghost` | `rgba(255,255,255,0.5)` | borda do botão ghost |
| `--color-accent` | `#FFC000` | fundo do botão primário |
| `--color-accent-hover` | `#917300` | hover do botão primário |
| `--color-on-accent` | `#000000` | texto sobre acento |
| `--color-danger` | `#FF5A4E` | erro |
| `--color-focus` | `#FFFFFF` | outline de foco |

- Acento dourado só no fundo do botão primário ("Buscar"); nunca em texto, ícone, temperatura, borda ou decoração.
- Vermelho só no ícone `error`, no título "Erro" e na borda de 1px do componente de erro; nunca em botões nem em texto corrido.
- Texto secundário sempre `#969696` (Ash `#7D7D7D` do DESIGN.md não é usado em texto: falha AA sobre `#202020`).

## Tipografia
- Roboto 400 (Google Fonts, fallback `'Helvetica Neue', Arial, sans-serif`): títulos, temperatura, valores e corpo — peso 400 domina.
- Roboto 700: só labels de indicador/horário (12px) e texto dos botões.
- Maior destaque: temperatura em `clamp(3.375rem, 2rem + 8vw, 7.5rem)` (54→120px), peso 400, line-height 0.92.
- Caixa alta via CSS (`uppercase`) em título, nome do local, condição, labels e botões; o texto no DOM fica em caixa normal (leitores de tela). Sem itálico.
- Ícones: Material Symbols Sharp (peso 400, FILL 0, GRAD 0, opsz 24), classe `material-symbols-sharp`.

## Links no `index.html`
- preconnect para `https://fonts.googleapis.com` e `https://fonts.gstatic.com` (crossorigin).
- `https://fonts.googleapis.com/css2?family=Roboto:wght@400;700&display=swap`
- `https://fonts.googleapis.com/css2?family=Material+Symbols+Sharp:opsz,wght,FILL,GRAD@24,400,0,0&icon_names=<ícones>&display=block` — `icon_names` com exatamente os ícones usados (lista na spec da funcionalidade), em ordem alfabética, separados por vírgula.

## `@theme` (`frontend/src/styles.css`)
Zerar os padrões — `--color-*: initial`, `--font-*: initial`, `--text-*: initial`, `--radius-*: initial`, `--shadow-*: initial`, `--breakpoint-*: initial` — e definir só:
- as cores da Paleta;
- `--font-sans: 'Roboto', 'Helvetica Neue', Arial, sans-serif`;
- `--font-weight-normal: 400`; `--font-weight-bold: 700`;
- `--breakpoint-md: 48rem`;
- `--container-page: 75rem`;
- `--spacing: 4px`;
- `--radius-card: 0`; `--radius-control: 0`;
- um token por tamanho de texto, cada um com seu `--line-height`:

| Token | Tamanho | Line-height | Uso |
|---|---|---|---|
| `--text-temp` | `clamp(3.375rem, 2rem + 8vw, 7.5rem)` | 0.92 | temperatura |
| `--text-display` | `2.5rem` (40px) | 1.15 | título h1 (≥768px) |
| `--text-heading` | `1.6875rem` (27px) | 1.37 | título h1 (<768px) e nome do local |
| `--text-condition` | `1.125rem` (18px) | 1.56 | condição |
| `--text-metric` | `1.5rem` (24px) | 1.2 | valor de indicador |
| `--text-body` | `1rem` (16px) | 1.5 | corpo, input e botões |
| `--text-caption` | `0.875rem` (14px) | 1.5 | "estado, país" |
| `--text-label` | `0.75rem` (12px) | 1.83 | label de indicador e horário; `--text-label--letter-spacing: 0.06rem` (0.96px), `--text-label--font-weight: 700` |
| `--text-icon` | `1.5rem` (24px) | 1 | demais ícones |
| `--text-icon-lg` | `3rem` (48px) | 1 | ícone de destaque (condição) |

## Dimensões e layout (únicos valores permitidos — não inventar fora desta lista)
- Container: max-width 1200px (`--container-page`) centrado; padding lateral 40px (≥768px) / 24px (<768px); padding vertical 48px (≥768px) / 24px (<768px).
- Escala de espaçamento: 4, 8, 16, 24, 32, 40, 48, 56px (Tailwind `--spacing: 4px` → só `1, 2, 4, 6, 8, 10, 12, 14`).
- Input e botões: altura 56px; input padding horizontal 16px, fundo `--color-bg`, borda 1px `--color-border`.
- Botão primário (dourado): fundo `--color-accent`, texto `--color-on-accent`, padding horizontal 24px.
- Botão ghost: padding horizontal 16px, borda 1px `--color-border-ghost`, texto 100% branco.
- Cards (conteúdo, skeleton e erro): fundo `--color-surface`, padding 40px (≥768px) / 24px (<768px); min-height definido na spec (componente de erro sem min-height).
- Skeleton: mesma estrutura de blocos e mesmas alturas de linha do card final (mesma altura final em ambos os breakpoints); blocos em `--color-surface-raised` com pulsação de opacidade.
- Itens de lista selecionáveis: min-height 56px, padding 16px, fundo `--color-surface`, gap 8px entre itens.
- Arredondamentos: `--radius-card: 0`, `--radius-control: 0` (nada arredondado).
- Sombra: nenhuma (profundidade só por camada de cor `#000` → `#202020` → `#494949`).
- Breakpoint único 768px: abaixo dele formulário empilhado (input e botões 100% de largura, gap 8px) e indicadores em 1 coluna; a partir dele formulário em linha (input flex 1, gap 8px) e indicadores em 3 colunas.

## Hover
- Botão primário: `#FFC000` → `#917300`.
- Ghost: fundo `--color-surface` + borda 100% branca.
- Item de lista: fundo `--color-surface-raised`.
- Interações só por cor (sem scale/translate).
