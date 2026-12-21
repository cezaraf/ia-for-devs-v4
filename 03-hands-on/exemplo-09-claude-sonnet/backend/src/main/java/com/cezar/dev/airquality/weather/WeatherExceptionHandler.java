package com.cezar.dev.airquality.weather;

import java.net.URI;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class WeatherExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(UpstreamUnavailableException.class)
    ResponseEntity<Object> unavailable(UpstreamUnavailableException ex, WebRequest request) {
        return problem(ex, request, HttpStatus.BAD_GATEWAY, "Serviço de clima indisponível.");
    }

    @ExceptionHandler(UpstreamTimeoutException.class)
    ResponseEntity<Object> timeout(UpstreamTimeoutException ex, WebRequest request) {
        return problem(ex, request, HttpStatus.GATEWAY_TIMEOUT, "O serviço de clima não respondeu a tempo.");
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ResponseEntity<Object> response = super.handleExceptionInternal(ex, body, headers, status, request);
        // type padrão (about:blank) é omitido na serialização; o contrato exige o campo `type`.
        if (response != null && response.getBody() instanceof ProblemDetail pd
                && (pd.getType() == null || "about:blank".equals(pd.getType().toString()))) {
            pd.setType(URI.create("urn:problem:" + status.value()));
        }
        return response;
    }

    private ResponseEntity<Object> problem(Exception ex, WebRequest request, HttpStatus status, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setTitle(status.getReasonPhrase());
        return handleExceptionInternal(ex, body, new HttpHeaders(), status, request);
    }
}
