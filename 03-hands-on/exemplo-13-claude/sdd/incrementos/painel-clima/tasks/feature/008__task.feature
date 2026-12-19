# language: pt

@FEAT-003
Funcionalidade: Clima da localização atual
  Como Visitante do painel
  Quero ver o clima de onde estou com um clique
  Para que eu não precise digitar o nome do lugar

  Regra: BR-015 - Localização pedida só no clique, com opções fixas

    @SCN-046
    Cenário: Permissão concedida
      Dado que o navegador concede a posição latitude -27.6153 e longitude -48.6318
      E que "/api/weather" devolve o clima dessa posição
      Quando o Visitante do painel clica "Usar minha localização"
      Então é feita uma requisição GET para "/api/weather" com latitude "-27.6153" e longitude "-48.6318"
      E o cartão exibe "Sua localização" e "-27.62, -48.63"

    @SCN-047
    Cenário: Botão indica a localização em andamento
      Dado que o navegador ainda não devolveu a posição
      Quando o Visitante do painel clica "Usar minha localização"
      Então o botão fica desabilitado com o texto "Localizando…"
      E a posição foi pedida com "enableHighAccuracy" false, "timeout" 10000 e "maximumAge" 600000

    @SCN-048
    Cenário: Permissão negada
      Dado que o navegador nega a permissão de localização
      Quando o Visitante do painel clica "Usar minha localização"
      Então aparece "Permissão de localização negada. Busque pelo nome da cidade." em texto secundário
      E nenhum elemento com "role" igual a "alert" é exibido
      E o campo "Cidade" e o botão "Buscar" continuam habilitados

    @SCN-049
    Esquema do Cenário: Localização indisponível
      Dado <situacao>
      Quando o Visitante do painel clica "Usar minha localização"
      Então aparece "Não foi possível obter sua localização." em texto secundário
      E nenhuma requisição para "/api/weather" é feita

      Exemplos:
        | situacao                                          |
        | que o navegador informa posição indisponível      |
        | que o navegador informa tempo esgotado            |
        | um navegador sem suporte a geolocalização         |

  Regra: BR-011 - Posição obsoleta não sobrescreve ação mais recente

    @SCN-050
    Cenário: Posição que chega depois de uma busca é descartada
      Dado uma localização pendente e uma busca posterior por "Curitiba" já disparada
      Quando o navegador devolve a posição
      Então nenhuma requisição para "/api/weather" com essa posição é feita
      E o botão "Usar minha localização" volta a ficar habilitado com o texto "Usar minha localização"
