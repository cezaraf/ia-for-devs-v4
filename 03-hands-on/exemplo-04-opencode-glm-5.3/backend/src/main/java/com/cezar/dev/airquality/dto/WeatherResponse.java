package com.cezar.dev.airquality.dto;

/**
 * Clima atual consolidado devolvido ao frontend.
 */
public record WeatherResponse(
        String city,
        String region,
        String country,
        double latitude,
        double longitude,
        double temperature,
        double apparentTemperature,
        int humidity,
        double precipitation,
        double windSpeed,
        int weatherCode,
        String description,
        boolean isDay,
        String observedAt) {
}
