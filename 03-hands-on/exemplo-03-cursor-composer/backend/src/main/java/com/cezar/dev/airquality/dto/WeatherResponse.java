package com.cezar.dev.airquality.dto;

public record WeatherResponse(
        String city,
        String country,
        String admin1,
        double latitude,
        double longitude,
        String observedAt,
        double temperatureCelsius,
        double apparentTemperatureCelsius,
        int relativeHumidityPercent,
        double windSpeedKmh,
        int weatherCode,
        String weatherDescription,
        String suggestedCity
) {
}