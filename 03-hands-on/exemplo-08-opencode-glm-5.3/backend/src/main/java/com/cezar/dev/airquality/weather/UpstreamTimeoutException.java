package com.cezar.dev.airquality.weather;

/**
 * Timeout de conexão/leitura na Open-Meteo. Mapeada para HTTP 504 pelo
 * {@link WeatherExceptionHandler}.
 */
public class UpstreamTimeoutException extends RuntimeException {

    public UpstreamTimeoutException() {
        super("O serviço de clima não respondeu a tempo.");
    }
}
