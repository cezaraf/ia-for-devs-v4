package com.cezar.dev.airquality.weather;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class WeatherExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(InvalidWeatherRequestException.class)
	public ResponseEntity<ProblemDetail> handleInvalidRequest(InvalidWeatherRequestException ex) {
		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
		problem.setTitle("Requisição inválida");
		problem.setDetail(ex.getDetail());
		return ResponseEntity.badRequest().body(problem);
	}

	@ExceptionHandler(UpstreamUnavailableException.class)
	public ResponseEntity<ProblemDetail> handleUpstreamUnavailable() {
		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_GATEWAY);
		problem.setTitle("Serviço indisponível");
		problem.setDetail("Serviço de clima indisponível.");
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(problem);
	}

	@ExceptionHandler(UpstreamTimeoutException.class)
	public ResponseEntity<ProblemDetail> handleUpstreamTimeout() {
		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.GATEWAY_TIMEOUT);
		problem.setTitle("Tempo esgotado");
		problem.setDetail("O serviço de clima não respondeu a tempo.");
		return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(problem);
	}
}