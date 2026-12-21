package com.cezar.dev.airquality.exceptions;

/**
 * Lançada quando alguma das APIs externas (Open-Meteo) falha ou responde de forma inesperada.
 */
public class WeatherServiceException extends RuntimeException {

    public WeatherServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
