package com.cezar.dev.airquality.weather;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Única classe que conhece URLs e JSON da Open-Meteo. */
@Component
public class OpenMeteoClient {

    private static final int MAX_CITIES = 5;

    private final RestClient geocoding;
    private final RestClient forecast;

    public OpenMeteoClient(
            RestClient.Builder builder,
            @Value("${openmeteo.geocoding.base-url}") String geocodingUrl,
            @Value("${openmeteo.forecast.base-url}") String forecastUrl) {
        this.geocoding = builder.clone().baseUrl(geocodingUrl).build();
        this.forecast = builder.clone().baseUrl(forecastUrl).build();
    }

    /** Dados brutos do objeto `current` do Forecast. */
    public record Current(
            String time,
            @JsonProperty("temperature_2m") Double temperature,
            @JsonProperty("apparent_temperature") Double apparentTemperature,
            @JsonProperty("relative_humidity_2m") Integer relativeHumidity,
            @JsonProperty("wind_speed_10m") Double windSpeed,
            @JsonProperty("wind_direction_10m") Double windDirection,
            @JsonProperty("weather_code") Integer weatherCode,
            @JsonProperty("is_day") Integer isDay) {
    }

    private record GeoResult(Long id, String name, @JsonProperty("feature_code") String featureCode,
            String admin2, String admin1, String country, Double latitude, Double longitude) {
    }

    private record GeoBody(List<GeoResult> results) {
    }

    private record ForecastBody(Current current) {
    }

    public List<CityResponse> searchCities(String name) {
        GeoBody body = call(() -> geocoding.get()
                .uri(u -> u.path("/v1/search")
                        .queryParam("name", name)
                        .queryParam("count", 10)
                        .queryParam("language", "pt")
                        .queryParam("format", "json")
                        .build())
                .retrieve().body(GeoBody.class));
        if (body == null || body.results() == null) {
            return List.of();
        }
        return body.results().stream()
                .filter(r -> r.featureCode() != null && r.featureCode().startsWith("PPL"))
                .filter(r -> r.id() != null && r.name() != null
                        && r.latitude() != null && r.longitude() != null)
                .limit(MAX_CITIES)
                .map(r -> new CityResponse(r.id(), r.name(), r.admin2(), r.admin1(), r.country(),
                        r.latitude(), r.longitude()))
                .toList();
    }

    public Current currentWeather(double latitude, double longitude) {
        ForecastBody body = call(() -> forecast.get()
                .uri(u -> u.path("/v1/forecast")
                        .queryParam("latitude", latitude)
                        .queryParam("longitude", longitude)
                        .queryParam("current", "temperature_2m,apparent_temperature,"
                                + "relative_humidity_2m,wind_speed_10m,wind_direction_10m,"
                                + "weather_code,is_day")
                        .queryParam("timezone", "auto")
                        .build())
                .retrieve().body(ForecastBody.class));
        Current c = body == null ? null : body.current();
        if (c == null || c.time() == null || c.temperature() == null
                || c.apparentTemperature() == null || c.relativeHumidity() == null
                || c.windSpeed() == null || c.windDirection() == null
                || c.weatherCode() == null || c.isDay() == null) {
            throw new UpstreamUnavailableException(null);
        }
        return c;
    }

    private <T> T call(java.util.function.Supplier<T> request) {
        try {
            return request.get();
        } catch (ResourceAccessException e) {
            throw isTimeout(e) ? new UpstreamTimeoutException(e) : new UpstreamUnavailableException(e);
        } catch (RestClientException e) {
            throw new UpstreamUnavailableException(e);
        }
    }

    private static boolean isTimeout(Throwable t) {
        for (Throwable c = t; c != null; c = c.getCause()) {
            if (c instanceof SocketTimeoutException || c instanceof HttpTimeoutException) {
                return true;
            }
            if (c.getCause() == c) {
                break;
            }
        }
        return false;
    }
}
