package com.cezar.dev.airquality.weather;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class WeatherExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String UNAVAILABLE_DETAIL = "Serviço de clima indisponível.";
    private static final String TIMEOUT_DETAIL = "O serviço de clima não respondeu a tempo.";

    @ExceptionHandler(UpstreamUnavailableException.class)
    public ProblemDetail upstreamUnavailable(HttpServletRequest request) {
        return problemOf(HttpStatus.BAD_GATEWAY, UNAVAILABLE_DETAIL, request);
    }

    @ExceptionHandler(UpstreamTimeoutException.class)
    public ProblemDetail upstreamTimeout(HttpServletRequest request) {
        return problemOf(HttpStatus.GATEWAY_TIMEOUT, TIMEOUT_DETAIL, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail invalidInput(IllegalArgumentException e, HttpServletRequest request) {
        return problemOf(HttpStatus.BAD_REQUEST, e.getMessage(), request);
    }

    private static ProblemDetail problemOf(HttpStatus status, String detail, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
