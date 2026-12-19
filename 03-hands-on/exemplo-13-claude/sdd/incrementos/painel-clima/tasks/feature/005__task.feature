# language: pt

@FEAT-001
Funcionalidade: Busca e escolha de cidade no painel
  Como Visitante do painel
  Quero buscar uma cidade pelo nome e escolher entre homônimos
  Para que o clima carregado seja exatamente o da cidade que procuro

  Regra: BR-001 - Termo com ao menos 2 caracteres após trim, sem requisição quando inválido

    @SCN-027
    Esquema do Cenário: Termo inválido não gera requisição
      Dado o campo "Cidade" <conteudo>
      Quando o Visitante do painel clica "Buscar"
      Então aparece "Digite ao menos 2 caracteres." referenciada por "aria-describedby" do campo, com "aria-invalid" igual a "true"
      E nenhuma requisição HTTP é feita

      Exemplos:
        | conteudo                                   |
        | vazio                                      |
        | com 3 espaços                              |
        | com "a"                                    |
        | com "a" entre espaços                      |

    @SCN-028
    Cenário: Enter no campo envia o termo aparado
      Dado o campo "Cidade" preenchido com "  Curitiba  "
      Quando o Visitante do painel pressiona Enter no campo
      Então é feita uma requisição GET para "/api/cities" com parâmetro "name" igual a "Curitiba"

  Regra: BR-005 - 1 cidade carrega direto, mais de 1 exige escolha, 0 informa ausência

    @SCN-029
    Cenário: Uma cidade carrega o clima direto
      Dado que "/api/cities?name=Reykjavik" devolve apenas "Reiquiavique" com latitude 64.13548 e longitude -21.89541
      Quando o Visitante do painel busca "Reykjavik"
      Então é feita uma requisição GET para "/api/weather" com latitude "64.13548" e longitude "-21.89541"
      E a lista de cidades não é exibida

    @SCN-030
    Cenário: Homônimos exibem a lista sem carregar o clima
      Dado que "/api/cities?name=São José" devolve 2 cidades "São José"
      Quando o Visitante do painel busca "São José"
      Então a lista exibe 2 botões com as linhas "Santa Catarina, Brasil" e "Braço do Norte — Santa Catarina, Brasil"
      E nenhuma requisição para "/api/weather" é feita

    @SCN-031
    Cenário: Escolha na lista carrega o clima da opção escolhida
      Dado a lista com "São José" de Santa Catarina e "São José" de Braço do Norte
      Quando o Visitante do painel escolhe "Braço do Norte — Santa Catarina, Brasil"
      Então é feita uma requisição GET para "/api/weather" com latitude "-28.21344" e longitude "-49.16383"

    @SCN-032
    Cenário: Nenhuma cidade encontrada
      Dado que "/api/cities?name=Xyzwq" devolve uma lista vazia
      Quando o Visitante do painel busca "Xyzwq"
      Então aparecem "Nenhuma cidade encontrada para "Xyzwq"." e "Tente "Cidade, UF" ou "Cidade, País"."
      E nenhum elemento com "role" igual a "alert" é exibido

  Regra: BR-004 - Linha 2 do candidato omite município nulo ou igual ao nome e partes nulas

    @SCN-033
    Esquema do Cenário: Linha 2 do candidato
      Dado um candidato com nome "<nome>", município "<municipio>", estado "<estado>" e país "<pais>"
      Quando a lista de cidades é exibida
      Então a linha 2 do candidato é "<linha2>"

      Exemplos:
        | nome     | municipio      | estado         | pais     | linha2                                  |
        | São José | São José       | Santa Catarina | Brasil   | Santa Catarina, Brasil                  |
        | São José | Braço do Norte | Santa Catarina | Brasil   | Braço do Norte — Santa Catarina, Brasil |
        | São José | (nulo)         | Saint Joseph   | Dominica | Saint Joseph, Dominica                  |
        | Vila     | (nulo)         | (nulo)         | Brasil   | Brasil                                  |
        | Vila     | Centro         | (nulo)         | (nulo)   | Centro                                  |

  Regra: RF-006 - Busca em andamento mantém o conteúdo anterior

    @SCN-034
    Cenário: Botão "Buscar" ocupado durante a busca
      Dado a lista de cidades de "São José" exibida
      Quando o Visitante do painel busca "Curitiba"
      Então, enquanto a resposta não chega, o botão "Buscar" está desabilitado com "aria-busy" igual a "true"
      E a lista de cidades de "São José" continua exibida

  Regra: BR-011 - Resultado da ação mais recente prevalece

    @SCN-035
    Cenário: Busca mais recente vence
      Dado uma busca por "Curitiba" ainda sem resposta
      Quando o Visitante do painel busca "São José"
      Então a requisição de "Curitiba" é cancelada
      E apenas a requisição de "São José" permanece pendente
      E, enquanto a resposta de "São José" não chega, o botão "Buscar" continua desabilitado com "aria-busy" igual a "true"
      E, quando a resposta de "São José" chega, só a lista de cidades de "São José" é exibida

    @SCN-052
    Cenário: Escolha na lista durante uma busca pendente libera o botão "Buscar"
      Dado a lista de cidades de "São José" exibida e uma busca por "Curitiba" ainda sem resposta
      Quando o Visitante do painel escolhe "Braço do Norte — Santa Catarina, Brasil"
      Então a requisição de "Curitiba" é cancelada
      E é feita uma requisição GET para "/api/weather" com latitude "-28.21344" e longitude "-49.16383"
      E o botão "Buscar" fica habilitado, sem "aria-busy" igual a "true"
