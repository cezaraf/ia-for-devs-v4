# language: pt

@FEAT-001 @FEAT-002 @FEAT-004
Funcionalidade: API pública de clima
  Como Visitante do painel
  Quero que o backend exponha busca de cidades e clima atual com erros padronizados
  Para que o painel mostre resultados e mensagens exatas sem falar com a Open-Meteo

  Regra: BR-005 - Busca devolve de 0 a 5 cidades no formato do contrato

    @SCN-012
    Cenário: Busca de cidades pela API
      Dado que o provedor devolve as cidades "São José" de Santa Catarina e "São José" de Braço do Norte
      Quando o cliente HTTP chama "GET /api/cities?name=São José"
      Então a resposta é 200 com um array de 2 objetos com "id", "name", "admin2", "admin1", "country", "latitude" e "longitude"

  Regra: BR-006 - Coordenadas válidas dentro dos limites

    @SCN-013
    Esquema do Cenário: Clima atual pela API
      Dado que o provedor devolve condições atuais com código 61, período dia e direção 45
      Quando o cliente HTTP chama "GET /api/weather?latitude=<latitude>&longitude=<longitude>"
      Então a resposta é 200 com os 9 campos do contrato, "description" "Chuva fraca" e "windDirectionCardinal" "NE"

      Exemplos:
        | latitude  | longitude |
        | -25.42778 | -49.27306 |
        | 90        | 180       |
        | -90       | -180      |

  Regra: BR-002 - Nome com 2 a 100 caracteres após trim

    @SCN-014
    Esquema do Cenário: Nome inválido é rejeitado
      Dado o backend em execução
      Quando o cliente HTTP chama "<requisicao>"
      Então a resposta é 400 em "application/problem+json" com detail "O parâmetro 'name' deve ter entre 2 e 100 caracteres."
      E o provedor não é consultado

      Exemplos:
        | requisicao                              |
        | GET /api/cities?name=a                  |
        | GET /api/cities                         |
        | GET /api/cities?name=%20%20%20          |
        | GET /api/cities?name=<101 caracteres>   |

    @SCN-015
    Cenário: Nome com espaços nas extremidades é aparado
      Dado que o provedor devolve 1 cidade
      Quando o cliente HTTP chama "GET /api/cities?name=%20ab%20"
      Então a resposta é 200 e o provedor recebe o termo "ab"

    @SCN-016
    Esquema do Cenário: Coordenadas inválidas são rejeitadas
      Dado o backend em execução
      Quando o cliente HTTP chama "<requisicao>"
      Então a resposta é 400 em "application/problem+json" com detail "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios."
      E o provedor não é consultado

      Exemplos:
        | requisicao                                  |
        | GET /api/weather?latitude=91&longitude=0    |
        | GET /api/weather?latitude=abc&longitude=0   |
        | GET /api/weather?latitude=0                 |
        | GET /api/weather?latitude=0&longitude=-181  |
        | GET /api/weather?latitude=NaN&longitude=0   |

  Regra: BR-014 - Falhas do provedor viram 502 ou 504

    @SCN-017
    Esquema do Cenário: Provedor indisponível
      Dado que o provedor está indisponível
      Quando o cliente HTTP chama "<requisicao>"
      Então a resposta é 502 em "application/problem+json" com detail "Serviço de clima indisponível."

      Exemplos:
        | requisicao                                |
        | GET /api/cities?name=Curitiba             |
        | GET /api/weather?latitude=0&longitude=0   |

    @SCN-018
    Esquema do Cenário: Provedor sem resposta a tempo
      Dado que o provedor não responde dentro do timeout
      Quando o cliente HTTP chama "<requisicao>"
      Então a resposta é 504 em "application/problem+json" com detail "O serviço de clima não respondeu a tempo."

      Exemplos:
        | requisicao                                |
        | GET /api/cities?name=Curitiba             |
        | GET /api/weather?latitude=0&longitude=0   |

  Regra: RNF-003 - Toda resposta de erro em ProblemDetail sem detalhes internos

    @SCN-019
    Cenário: Rota inexistente
      Dado o backend em execução
      Quando o cliente HTTP chama "GET /api/inexistente"
      Então a resposta é 404 em "application/problem+json" com "instance" "/api/inexistente"

  Regra: RNF-010 - Healthcheck preservado

    @SCN-020
    Cenário: Healthcheck continua respondendo
      Dado o backend em execução
      Quando o cliente HTTP chama "GET /healthcheck"
      Então a resposta é 200 com corpo "OK"

  Regra: RNF-002 - Coordenadas do Visitante do painel não são registradas em log

    @SCN-051
    Esquema do Cenário: Coordenadas ausentes do log da aplicação
      Dado que o provedor <comportamento>
      Quando o cliente HTTP chama "GET /api/weather?latitude=-27.6153&longitude=-48.6318"
      Então a resposta tem status <status>
      E a saída de log capturada durante a requisição não contém "-27.6153" nem "-48.6318"

      Exemplos:
        | comportamento                       | status |
        | devolve as condições atuais         | 200    |
        | está indisponível                   | 502    |
        | não responde dentro do timeout      | 504    |
