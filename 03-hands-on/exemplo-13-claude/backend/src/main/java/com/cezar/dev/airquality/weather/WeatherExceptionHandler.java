package com.cezar.dev.airquality.weather;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class WeatherExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(WeatherExceptionHandler.class);

    @ExceptionHandler(UpstreamUnavailableException.class)
    ProblemDetail unavailable() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Serviço de clima indisponível.");
    }

    @ExceptionHandler(UpstreamTimeoutException.class)
    ProblemDetail timeout() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.GATEWAY_TIMEOUT, "O serviço de clima não respondeu a tempo.");
    }

    // 4xx da infraestrutura (404, 405, 406, 415...) com detail fixo em pt-BR; 400 mantém o detail do service
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ResponseEntity<Object> response = super.handleExceptionInternal(ex, body, headers, status, request);
        if (response != null && response.getBody() instanceof ProblemDetail pd && status.is4xxClientError()
                && status.value() != 400)
            pd.setDetail(switch (status.value()) {
                case 404 -> "Recurso não encontrado.";
                case 405 -> "Método não permitido.";
                case 406 -> "Formato de resposta não suportado.";
                case 415 -> "Tipo de conteúdo não suportado.";
                default -> "Requisição não suportada.";
            });
        return response;
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail unexpected(Exception e) {
        log.error("Erro interno não previsto", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor.");
    }
}
