package com.cezar.dev.airquality.weather;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Única classe que conhece URLs e JSON da Open-Meteo. Traduz falhas upstream em
 * {@link UpstreamUnavailableException} (502) ou {@link UpstreamTimeoutException} (504).
 */
@Component
public class OpenMeteoClient {

    private final RestClient geocodingRestClient;
    private final RestClient forecastRestClient;

    public OpenMeteoClient(
            RestClient.Builder restClientBuilder,
            @Value("${openmeteo.geocoding.base-url}") String geocodingBaseUrl,
            @Value("${openmeteo.forecast.base-url}") String forecastBaseUrl) {
        this.geocodingRestClient = restClientBuilder.clone().baseUrl(geocodingBaseUrl).build();
        this.forecastRestClient = restClientBuilder.clone().baseUrl(forecastBaseUrl).build();
    }

    public List<GeoPlace> searchPlaces(String name) {
        GeocodingResponse response;
        try {
            response = geocodingRestClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/search")
                            .queryParam("name", name)
                            .queryParam("count", 10)
                            .queryParam("language", "pt")
                            .queryParam("format", "json")
                            .build())
                    .retrieve()
                    .body(GeocodingResponse.class);
        } catch (ResourceAccessException e) {
            throw translate(e);
        } catch (org.springframework.web.client.RestClientException e) {
            throw new UpstreamUnavailableException();
        }
        if (response == null || response.results() == null) {
            return List.of();
        }
        return response.results().stream()
                .map(r -> new GeoPlace(r.id(), r.name(), r.featureCode(), r.admin2(), r.admin1(),
                        r.country(), r.latitude(), r.longitude()))
                .toList();
    }

    public CurrentForecast currentForecast(double latitude, double longitude) {
        ForecastResponse response;
        try {
            response = forecastRestClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/forecast")
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("current", "temperature_2m,apparent_temperature,"
                                    + "relative_humidity_2m,wind_speed_10m,wind_direction_10m,"
                                    + "weather_code,is_day")
                            .queryParam("timezone", "auto")
                            .build())
                    .retrieve()
                    .body(ForecastResponse.class);
        } catch (ResourceAccessException e) {
            throw translate(e);
        } catch (org.springframework.web.client.RestClientException e) {
            throw new UpstreamUnavailableException();
        }
        if (response == null || response.current() == null) {
            throw new UpstreamUnavailableException();
        }
        Current c = response.current();
        return new CurrentForecast(c.time(), c.temperature2m(), c.apparentTemperature(),
                c.relativeHumidity2m(), c.windSpeed10m(), c.windDirection10m(), c.weatherCode(),
                c.isDay());
    }

    private static RuntimeException translate(ResourceAccessException e) {
        for (Throwable cause = e; cause != null; cause = cause.getCause()) {
            if (cause instanceof SocketTimeoutException || cause instanceof HttpTimeoutException) {
                return new UpstreamTimeoutException();
            }
        }
        return new UpstreamUnavailableException();
    }

    // ---- DTOs públicos de saída (sem JSON) ----

    public record GeoPlace(long id, String name, String featureCode, String admin2, String admin1,
            String country, double latitude, double longitude) {
    }

    public record CurrentForecast(String time, double temperature, double apparentTemperature,
            int relativeHumidity, double windSpeed, double windDirectionDegrees, int weatherCode,
            boolean isDay) {
    }

    // ---- DTOs do JSON da Open-Meteo (privados desta classe) ----

    private record GeocodingResponse(List<GeoResult> results) {
    }

    private record GeoResult(long id, String name, @JsonProperty("feature_code") String featureCode,
            String admin2, String admin1, String country, double latitude, double longitude) {
    }

    private record ForecastResponse(Current current) {
    }

    private record Current(String time, @JsonProperty("temperature_2m") double temperature2m,
            @JsonProperty("apparent_temperature") double apparentTemperature,
            @JsonProperty("relative_humidity_2m") int relativeHumidity2m,
            @JsonProperty("wind_speed_10m") double windSpeed10m,
            @JsonProperty("wind_direction_10m") double windDirection10m,
            @JsonProperty("weather_code") int weatherCode,
            @JsonProperty("is_day") boolean isDay) {
    }
}
