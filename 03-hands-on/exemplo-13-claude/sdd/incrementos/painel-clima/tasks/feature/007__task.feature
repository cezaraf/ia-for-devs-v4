# language: pt

@FEAT-004
Funcionalidade: Falhas no painel e "Tentar novamente"
  Como Visitante do painel
  Quero ver o motivo da falha e repetir a consulta com um clique
  Para que eu obtenha o resultado sem redigitar a busca

  Regra: BR-013 - Mensagem por tipo de falha no componente de erro

    @SCN-041
    Cenário: Provedor indisponível
      Dado que "/api/cities?name=Curitiba" responde 502 com ProblemDetail
      Quando o Visitante do painel busca "Curitiba"
      Então aparece um elemento com "role" igual a "alert", o título "Erro", a mensagem "Serviço de clima indisponível. Tente novamente em instantes." e o botão "Tentar novamente"

    @SCN-042
    Cenário: Provedor sem resposta a tempo
      Dado que "/api/weather" responde 504 com ProblemDetail
      Quando o clima de uma cidade é carregado
      Então aparece a mensagem "O serviço de clima demorou para responder. Tente novamente." com o botão "Tentar novamente"

    @SCN-043
    Esquema do Cenário: Backend inacessível
      Dado que a requisição para "/api/cities" falha com <falha>
      Quando o Visitante do painel busca "Curitiba"
      Então aparece a mensagem "Não foi possível conectar ao servidor." com o botão "Tentar novamente"

      Exemplos:
        | falha                                    |
        | status 0 sem resposta                    |
        | status 500 "text/plain" com corpo vazio  |

    @SCN-044
    Cenário: Rejeição inesperada exibe o detail do backend
      Dado que "/api/cities" responde 400 com ProblemDetail de detail "O parâmetro 'name' deve ter entre 2 e 100 caracteres."
      Quando o Visitante do painel busca "Curitiba"
      Então aparece a mensagem "O parâmetro 'name' deve ter entre 2 e 100 caracteres." com o botão "Tentar novamente"

  Regra: BR-012 - "Tentar novamente" repete a última requisição que falhou, sem retry automático

    @SCN-045
    Esquema do Cenário: Repetição da requisição que falhou
      Dado o componente de erro após a falha de "<requisicao>"
      Quando o Visitante do painel clica "Tentar novamente"
      Então uma nova requisição "<requisicao>" é feita com os mesmos parâmetros
      E nenhuma outra requisição foi feita entre a falha e o clique

      Exemplos:
        | requisicao                                         |
        | GET /api/cities?name=Curitiba                      |
        | GET /api/weather?latitude=-25.42778&longitude=-49.27306 |
