package com.cezar.dev.airquality.weather;

import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler; import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
@RestControllerAdvice public class WeatherExceptionHandler extends ResponseEntityExceptionHandler {
 @ExceptionHandler(IllegalArgumentException.class) ProblemDetail invalid(IllegalArgumentException e){return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,e.getMessage());}
 @ExceptionHandler(MethodArgumentTypeMismatchException.class) ProblemDetail mismatch(){return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,"Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.");}
 @ExceptionHandler(UpstreamUnavailableException.class) ProblemDetail unavailable(){return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,"Serviço de clima indisponível.");}
 @ExceptionHandler(UpstreamTimeoutException.class) ProblemDetail timeout(){return ProblemDetail.forStatusAndDetail(HttpStatus.GATEWAY_TIMEOUT,"O serviço de clima não respondeu a tempo.");}
}