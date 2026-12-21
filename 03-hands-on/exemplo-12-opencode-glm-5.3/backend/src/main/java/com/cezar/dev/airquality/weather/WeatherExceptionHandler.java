package com.cezar.dev.airquality.weather;

import java.net.URI;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Converte todas as falhas em {@link ProblemDetail} (application/problem+json), com {@code detail}
 * em pt-BR conforme a spec: 400 (validação), 502 (upstream indisponível) e 504 (timeout).
 */
@RestControllerAdvice
public class WeatherExceptionHandler extends ResponseEntityExceptionHandler {

    static final String NAME_DETAIL = WeatherService.NAME_DETAIL;
    static final String COORDINATES_DETAIL = WeatherService.COORDINATES_DETAIL;

    @ExceptionHandler(UpstreamUnavailableException.class)
    ResponseEntity<ProblemDetail> handleUpstreamUnavailable(
            UpstreamUnavailableException exception, ServletWebRequest request) {
        return problem(HttpStatus.BAD_GATEWAY, "Serviço de clima indisponível.", request);
    }

    @ExceptionHandler(UpstreamTimeoutException.class)
    ResponseEntity<ProblemDetail> handleUpstreamTimeout(
            UpstreamTimeoutException exception, ServletWebRequest request) {
        return problem(HttpStatus.GATEWAY_TIMEOUT, "O serviço de clima não respondeu a tempo.", request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ProblemDetail> handleIllegalArgument(
            IllegalArgumentException exception, ServletWebRequest request) {
        String detail = exception.getMessage() != null ? exception.getMessage() : NAME_DETAIL;
        return problem(HttpStatus.BAD_REQUEST, detail, request);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        String detail = "name".equals(exception.getParameterName()) ? NAME_DETAIL : COORDINATES_DETAIL;
        return handleExceptionInternal(exception, problemBody(status, detail, request),
                withProblemContentType(headers), status, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            org.springframework.beans.TypeMismatchException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        String detail = exception instanceof MethodArgumentTypeMismatchException mismatch
                && "name".equals(mismatch.getName()) ? NAME_DETAIL : COORDINATES_DETAIL;
        return handleExceptionInternal(exception, problemBody(status, detail, request),
                withProblemContentType(headers), status, request);
    }

    private static ResponseEntity<ProblemDetail> problem(
            HttpStatus status, String detail, ServletWebRequest request) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemBody(status, detail, request));
    }

    private static ProblemDetail problemBody(HttpStatusCode status, String detail, WebRequest request) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(HttpStatus.valueOf(status.value()).getReasonPhrase());
        problemDetail.setType(URI.create("about:blank"));
        if (request instanceof ServletWebRequest servletWebRequest) {
            problemDetail.setInstance(
                    URI.create(servletWebRequest.getRequest().getRequestURI()));
        }
        return problemDetail;
    }

    private static HttpHeaders withProblemContentType(HttpHeaders headers) {
        HttpHeaders mutableHeaders = new HttpHeaders();
        mutableHeaders.putAll(headers);
        if (mutableHeaders.getContentType() == null) {
            mutableHeaders.setContentType(MediaType.APPLICATION_PROBLEM_JSON);
        }
        return mutableHeaders;
    }
}
