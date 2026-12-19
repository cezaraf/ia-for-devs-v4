# language: pt

@FEAT-005
Funcionalidade: Shell do painel e cliente da API
  Como Visitante do painel
  Quero abrir um painel "Clima" que só conversa com o backend da aplicação
  Para que eu consulte o clima sem que o navegador chame serviços externos de clima

  Regra: RNF-008 - Textos em pt-BR e título "Clima"

    @SCN-021
    Cenário: Painel inicial
      Dado o painel recém-carregado
      Quando a página inicial é renderizada
      Então o h1 é "Clima", aparece "Digite uma cidade para ver o clima agora." e nenhuma requisição HTTP é feita
      E a região de resultado tem "aria-live" igual a "polite"

  Regra: RNF-001 - Navegador só fala com o backend da aplicação

    # sem caminho de erro/limite aplicável no cliente: falhas HTTP são cobertas em feature/007 (SCN-041..SCN-045)

    @SCN-022
    Cenário: Cliente busca cidades por URL relativa
      Dado o serviço de API do frontend
      Quando busca cidades por "São José, SC"
      Então é feita uma requisição GET para "/api/cities" com parâmetro "name" igual a "São José, SC"

    @SCN-023
    Cenário: Cliente busca clima por URL relativa
      Dado o serviço de API do frontend
      Quando busca o clima de latitude -27.61528 e longitude -48.6275
      Então é feita uma requisição GET para "/api/weather" com parâmetros "latitude" "-27.61528" e "longitude" "-48.6275"

    @SCN-024 @MANUAL-ONLY
    Cenário: Aba Network só mostra o backend e o Google Fonts
      Dado o painel aberto no navegador com backend e Open-Meteo disponíveis
      Quando o Visitante do painel percorre a jornada de busca, escolha e localização
      Então a aba Network só registra requisições para "/api/*" e para o Google Fonts

  Regra: RNF-005 - Acessibilidade WCAG AA

    @SCN-025 @MANUAL-ONLY
    Cenário: Foco visível por teclado
      Dado o painel aberto no navegador
      Quando o Visitante do painel percorre os controles com Tab
      Então todo controle focado mostra contorno branco sólido de 2px com afastamento de 2px e é acionável por Enter ou Espaço

    @SCN-026 @MANUAL-ONLY
    Cenário: Contraste mínimo
      Dado o painel exibindo textos, bordas de controle, o botão "Buscar" e a lista de cidades
      Quando o contraste é medido em repouso e com o ponteiro sobre um item da lista
      Então todo texto tem contraste de pelo menos 4,5:1 e toda borda de controle de pelo menos 3:1
