package com.cezar.dev.airquality.weather;

/**
 * Falha de comunicação com a Open-Meteo (4xx/5xx, conexão ou JSON inválido).
 * Mapeada para HTTP 502 pelo {@link WeatherExceptionHandler}.
 */
public class UpstreamUnavailableException extends RuntimeException {

    public UpstreamUnavailableException() {
        super("Serviço de clima indisponível.");
    }
}
