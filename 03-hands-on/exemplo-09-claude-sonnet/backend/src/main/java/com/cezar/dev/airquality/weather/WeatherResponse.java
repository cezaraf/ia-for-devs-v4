package com.cezar.dev.airquality.weather;

public record WeatherResponse(
        String observedAt,
        double temperature,
        double apparentTemperature,
        int relativeHumidity,
        double windSpeed,
        String windDirectionCardinal,
        int weatherCode,
        String description,
        String icon) {
}
