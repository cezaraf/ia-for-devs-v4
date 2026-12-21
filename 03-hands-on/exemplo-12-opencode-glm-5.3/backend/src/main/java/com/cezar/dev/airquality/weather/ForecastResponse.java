package com.cezar.dev.airquality.weather;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Resposta bruta da Forecast da Open-Meteo ({@code /v1/forecast}); o clima atual vem no objeto
 * {@code current}.
 */
public record ForecastResponse(Current current) {

    public record Current(
            String time,
            @JsonProperty("temperature_2m") Double temperature2m,
            @JsonProperty("apparent_temperature") Double apparentTemperature,
            @JsonProperty("relative_humidity_2m") Integer relativeHumidity2m,
            @JsonProperty("wind_speed_10m") Double windSpeed10m,
            @JsonProperty("wind_direction_10m") Double windDirection10m,
            @JsonProperty("weather_code") Integer weatherCode,
            @JsonProperty("is_day") Integer isDay) {
    }
}
