# Erros e mensagens

## Backend — formato
- Toda resposta de erro em `application/problem+json` (`ProblemDetail`) com `type`, `title`, `status`, `detail`, `instance`.
- `detail` em pt-BR, com o texto exato definido na spec da funcionalidade.
- Nunca expor stack trace, mensagem de exceção ou corpo do serviço externo.

## Backend — status
| Situação | Status | Origem |
|---|---|---|
| Parâmetro ausente, vazio, não numérico ou fora do intervalo/tamanho | 400 | validação manual no service; parâmetro ausente ou de tipo inválido detectado pelo Spring usa o mesmo `detail` |
| Upstream respondeu 4xx/5xx, falhou a conexão ou devolveu JSON inválido/incompleto | 502 | `UpstreamUnavailableException` |
| Timeout de conexão (3s) ou leitura (5s) no upstream | 504 | `UpstreamTimeoutException` |

## Frontend — exibição
- Todos os textos da UI em pt-BR.
- Validação de campo: mensagem inline abaixo do input (`aria-describedby`, `aria-invalid="true"`), sem requisição.
- Resultado vazio não é erro: texto neutro na região de resultado, sem componente de erro.
- Falhas de APIs do navegador (permissão negada, indisponível, timeout): mensagem inline em texto secundário, sem componente de erro.
- Falhas de requisição vão para o componente de erro da funcionalidade, sempre com o botão "Tentar novamente":

| Falha | Mensagem |
|---|---|
| 502 | texto de indisponibilidade definido na spec |
| 504 | texto de timeout definido na spec |
| Backend inacessível (status 0) | "Não foi possível conectar ao servidor." |
| 400 inesperado | o `detail` do ProblemDetail |

- "Tentar novamente" repete a última requisição que falhou (mesmos parâmetros). Sem retry automático.
