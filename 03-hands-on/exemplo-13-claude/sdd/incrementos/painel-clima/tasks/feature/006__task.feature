# language: pt

@FEAT-002
Funcionalidade: Exibição do clima atual no painel
  Como Visitante do painel
  Quero ver temperatura, condição e indicadores da cidade escolhida
  Para que eu saiba como está o tempo agora nela

  Regra: RF-006 - Carregamento indicado por placeholder com a estrutura do cartão

    @SCN-036
    Cenário: Placeholder durante o carregamento do clima
      Dado que a busca resolveu 1 cidade
      Quando a requisição para "/api/weather" ainda não respondeu
      Então o placeholder com "aria-busy" igual a "true" e o texto "Carregando clima" é exibido
      E o cartão de clima não é exibido

  Regra: BR-009 e BR-017 - Cartão com unidades fixas e crédito à fonte

    @SCN-037
    Cenário: Cartão de clima completo
      Dado o clima de "Curitiba" ("Paraná", "Brasil") sendo carregado
      Quando "/api/weather" responde temperatura 23.4, sensação 24.1, umidade 65, vento 11.9 "NE", "Chuva fraca", ícone "rainy" e horário "2026-12-15T14:30"
      Então o cartão exibe "Curitiba", "Paraná, Brasil", o ícone "rainy", "23°C" e "Chuva fraca"
      E exibe "Sensação térmica" "24°C", "Umidade" "65%" e "Vento" "12 km/h NE"
      E exibe "Atualizado às 14:30 (horário local)" e "Dados: Open-Meteo.com (CC BY 4.0)"

  Regra: BR-010 - Temperatura arredondada para inteiro

    @SCN-038
    Esquema do Cenário: Arredondamento da temperatura
      Dado o clima de uma cidade sendo carregado
      Quando "/api/weather" responde temperatura <temperatura>
      Então o cartão exibe "<exibido>"

      Exemplos:
        | temperatura | exibido |
        | 23.5        | 24°C    |
        | -2.6        | -3°C    |
        | -0.4        | 0°C     |

  Regra: RNF-006 - Layout responsivo com alturas iguais

    @SCN-039 @MANUAL-ONLY
    Esquema do Cenário: Layout por largura de tela
      Dado o painel aberto em viewport de <largura> de largura
      Quando o clima de uma cidade é carregado
      Então não há rolagem horizontal, o formulário está <formulario>, os indicadores estão em <colunas> e placeholder e cartão têm a mesma altura, de no mínimo 360px

      Exemplos:
        | largura | formulario | colunas   |
        | 375px   | empilhado  | 1 coluna  |
        | 768px   | em linha   | 3 colunas |

  Regra: RNF-005 - Movimento reduzido respeitado

    @SCN-040 @MANUAL-ONLY
    Cenário: Pulsação desligada com movimento reduzido
      Dado o sistema operacional com "prefers-reduced-motion: reduce"
      Quando o placeholder de carregamento é exibido
      Então os blocos do placeholder não pulsam
