# Acessibilidade

- Foco visível em todo interativo: outline 2px sólido `--color-focus`, offset 2px; nunca `outline: none` sem substituto.
- Contraste mínimo WCAG AA: 4,5:1 para texto, 3:1 para bordas de controle.
- Alvos de toque ≥ 48px (todos os controles têm 56px).
- Todo controle acionável por teclado (Tab para chegar, Enter/Espaço para acionar); Enter no input envia o formulário.
- Região de resultado com `aria-live="polite"`.
- Componente de erro com `role="alert"`.
- Skeleton com `aria-busy="true"` e texto só para leitor de tela (definido na spec).
- Ícones decorativos com `aria-hidden="true"`; todo botão tem texto.
- Caixa alta só via CSS; o texto no DOM fica em caixa normal.
- `prefers-reduced-motion: reduce` desliga a pulsação do skeleton.
- Interações só por cor (sem scale/translate).
