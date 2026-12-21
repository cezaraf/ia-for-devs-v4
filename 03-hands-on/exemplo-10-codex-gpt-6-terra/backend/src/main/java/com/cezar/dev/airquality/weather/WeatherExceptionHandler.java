package com.cezar.dev.airquality.weather;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
@RestControllerAdvice
public class WeatherExceptionHandler extends ResponseEntityExceptionHandler {
  private ProblemDetail problem(HttpStatus status, String detail) { return ProblemDetail.forStatusAndDetail(status,detail); }
  @ExceptionHandler(IllegalArgumentException.class) ProblemDetail invalid(IllegalArgumentException e) { return problem(HttpStatus.BAD_REQUEST, e.getMessage()); }
  @ExceptionHandler(MethodArgumentTypeMismatchException.class) ProblemDetail mismatch(MethodArgumentTypeMismatchException e) { return problem(HttpStatus.BAD_REQUEST, WeatherService.COORD_ERROR); }
  @ExceptionHandler(UpstreamUnavailableException.class) ProblemDetail unavailable() { return problem(HttpStatus.BAD_GATEWAY,"Serviço de clima indisponível."); }
  @ExceptionHandler(UpstreamTimeoutException.class) ProblemDetail timeout() { return problem(HttpStatus.GATEWAY_TIMEOUT,"O serviço de clima não respondeu a tempo."); }
}
