# language: pt

@FEAT-001 @FEAT-002 @FEAT-004
Funcionalidade: Integração do backend com a Open-Meteo
  Como Visitante do painel
  Quero que o backend consulte a Open-Meteo e devolva só cidades habitadas
  Para que eu escolha entre no máximo 5 cidades reais, sem aeroportos

  Regra: BR-003 - Só locais habitados, os 5 primeiros na ordem do provedor

    @SCN-001
    Cenário: Aeroporto é descartado e sobra uma cidade
      Dado que a Geocoding devolve para "Reykjavik" um item "PPLC" "Reiquiavique" e um item "AIRP" "Reykjavik Airport"
      Quando o backend busca cidades por "Reykjavik"
      Então a lista devolvida tem 1 cidade com nome "Reiquiavique"

    @SCN-002
    Cenário: Mais de 5 locais habitados são limitados aos 5 primeiros
      Dado que a Geocoding devolve 7 itens "PPL" seguidos de 2 itens "AIRP"
      Quando o backend busca cidades por "Curitiba"
      Então a lista devolvida tem 5 cidades na ordem dos 5 primeiros itens "PPL"

    @SCN-003
    Esquema do Cenário: Resposta sem local habitado vira lista vazia
      Dado que a Geocoding devolve <resposta>
      Quando o backend busca cidades por "Xyzwq"
      Então a lista devolvida é vazia

      Exemplos:
        | resposta                          |
        | um objeto sem o campo "results"   |
        | "results" só com itens "AIRP"     |

  Regra: BR-016 - Termo repassado ao provedor sem interpretação do qualificador

    @SCN-004
    Cenário: Parâmetros da consulta de cidades
      Dado que a Geocoding está disponível
      Quando o backend busca cidades por "São José, SC"
      Então a requisição à Geocoding tem "name" igual a "São José, SC" codificado, "count" igual a "10", "language" igual a "pt" e "format" igual a "json"

  Regra: BR-009 - Clima atual em unidades padrão e no fuso do local

    @SCN-005
    Cenário: Consulta das condições atuais
      Dado que a Forecast devolve "current" com "time" "2026-12-15T14:30", "temperature_2m" 23.4 e "weather_code" 61
      Quando o backend consulta o clima de latitude -25.42778 e longitude -49.27306
      Então a requisição à Forecast tem "current" com os 7 campos da spec e "timezone" igual a "auto"
      E as condições devolvidas têm horário "2026-12-15T14:30", temperatura 23.4 e código 61

  Regra: BR-014 - Falhas do provedor viram "indisponível" ou "sem resposta a tempo"

    @SCN-006
    Esquema do Cenário: Falha do provedor é classificada como indisponível
      Dado que o provedor <falha>
      Quando o backend faz a consulta
      Então o backend sinaliza o provedor como indisponível

      Exemplos:
        | falha                                        |
        | responde 500                                 |
        | responde 429                                 |
        | devolve JSON inválido                        |
        | recusa a conexão                             |
        | devolve a Forecast sem o objeto "current"    |
        | devolve um item "PPL" sem "latitude"         |

    @SCN-007
    Esquema do Cenário: Tempo esgotado é classificado como sem resposta a tempo
      Dado que a chamada ao provedor falha com <excecao>
      Quando o backend faz a consulta
      Então o backend sinaliza o provedor como sem resposta a tempo

      Exemplos:
        | excecao                             |
        | java.net.SocketTimeoutException     |
        | java.net.http.HttpTimeoutException  |
