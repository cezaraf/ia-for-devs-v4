# language: pt

@FEAT-002
Funcionalidade: Mapeamento do clima atual
  Como Visitante do painel
  Quero ver a condição do tempo em português com ícone e o vento com ponto cardeal
  Para que eu entenda o clima atual sem interpretar códigos numéricos

  Regra: BR-007 - Condição derivada do código WMO e de dia/noite

    # O teste parametrizado cobre todos os códigos da BR-007; os exemplos abaixo são representativos.
    @SCN-008
    Esquema do Cenário: Código WMO conhecido
      Dado condições atuais com código <codigo> no período <periodo>
      Quando o service monta a resposta de clima
      Então a descrição é "<descricao>" e o ícone é "<icone>"

      Exemplos:
        | codigo | periodo | descricao                  | icone               |
        | 0      | dia     | Céu limpo                  | sunny               |
        | 0      | noite   | Céu limpo                  | bedtime             |
        | 1      | dia     | Predominantemente limpo    | partly_cloudy_day   |
        | 2      | noite   | Parcialmente nublado       | partly_cloudy_night |
        | 3      | noite   | Nublado                    | cloud               |
        | 48     | dia     | Nevoeiro com geada         | foggy               |
        | 55     | dia     | Garoa intensa              | rainy               |
        | 56     | noite   | Garoa congelante fraca     | weather_mix         |
        | 61     | dia     | Chuva fraca                | rainy               |
        | 67     | dia     | Chuva congelante forte     | weather_mix         |
        | 77     | noite   | Grãos de neve              | weather_snowy       |
        | 82     | dia     | Pancadas de chuva violentas| rainy               |
        | 86     | noite   | Pancadas de neve fortes    | weather_snowy       |
        | 99     | noite   | Trovoada com granizo forte | thunderstorm        |

    @SCN-009
    Cenário: Código fora da tabela
      Dado condições atuais com código 42 no período dia
      Quando o service monta a resposta de clima
      Então a descrição é "Condição desconhecida" e o ícone é "cloud"

  Regra: BR-008 - Graus convertidos em 8 pontos cardeais por round(graus / 45) % 8

    @SCN-010
    Esquema do Cenário: Direção do vento em ponto cardeal
      Dado a direção do vento de <graus> graus
      Quando o service converte a direção
      Então o ponto cardeal é "<ponto>"

      Exemplos:
        | graus | ponto |
        | 0     | N     |
        | 22.4  | N     |
        | 22.5  | NE    |
        | 90    | L     |
        | 135   | SE    |
        | 180   | S     |
        | 225   | SO    |
        | 270   | O     |
        | 315   | NO    |
        | 337.5 | N     |
        | 360   | N     |

  Regra: BR-009 - Resposta de clima com os campos do contrato

    @SCN-011
    Cenário: Condições atuais mapeadas para a resposta
      Dado condições atuais com horário "2026-12-15T14:30", temperatura 23.4, sensação 24.1, umidade 65, vento 11.9, direção 45, código 61 e período dia
      Quando o service monta a resposta de clima
      Então a resposta tem "observedAt" "2026-12-15T14:30", "temperature" 23.4, "apparentTemperature" 24.1, "relativeHumidity" 65, "windSpeed" 11.9, "windDirectionCardinal" "NE", "weatherCode" 61, "description" "Chuva fraca" e "icon" "rainy"
