package com.cezar.dev.airquality.weather;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OpenMeteoClient {

    private static final int MAX_CITIES = 5;
    private static final String CURRENT_FIELDS =
            "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,wind_direction_10m,weather_code,is_day";

    private final RestClient geocoding;
    private final RestClient forecast;

    public OpenMeteoClient(
            RestClient.Builder builder,
            @Value("${openmeteo.geocoding.base-url}") String geocodingBaseUrl,
            @Value("${openmeteo.forecast.base-url}") String forecastBaseUrl) {
        this.geocoding = builder.clone().baseUrl(geocodingBaseUrl).build();
        this.forecast = builder.clone().baseUrl(forecastBaseUrl).build();
    }

    public List<CityResponse> searchCities(String name) {
        GeocodingBody body = call(() -> geocoding.get()
                .uri(u -> u.path("/v1/search")
                        .queryParam("name", "{name}")
                        .queryParam("count", 10)
                        .queryParam("language", "pt")
                        .queryParam("format", "json")
                        .build(name))
                .retrieve()
                .body(GeocodingBody.class));
        if (body == null) {
            throw new UpstreamUnavailableException("Resposta vazia do geocoding");
        }
        if (body.results() == null) {
            return List.of();
        }
        return body.results().stream()
                .filter(r -> r.featureCode() != null && r.featureCode().startsWith("PPL"))
                .filter(r -> r.id() != null && r.name() != null && r.latitude() != null && r.longitude() != null)
                .limit(MAX_CITIES)
                .map(r -> new CityResponse(r.id(), r.name(), r.admin2(), r.admin1(), r.country(),
                        r.latitude(), r.longitude()))
                .toList();
    }

    public Current currentWeather(double latitude, double longitude) {
        String lat = BigDecimal.valueOf(latitude).toPlainString();
        String lon = BigDecimal.valueOf(longitude).toPlainString();
        ForecastBody body = call(() -> forecast.get()
                .uri(u -> u.path("/v1/forecast")
                        .queryParam("latitude", "{lat}")
                        .queryParam("longitude", "{lon}")
                        .queryParam("current", CURRENT_FIELDS)
                        .queryParam("timezone", "auto")
                        .build(lat, lon))
                .retrieve()
                .body(ForecastBody.class));
        Current c = body == null ? null : body.current();
        if (c == null || c.time() == null || c.temperature() == null || c.apparentTemperature() == null
                || c.relativeHumidity() == null || c.windSpeed() == null || c.windDirection() == null
                || c.weatherCode() == null || c.isDay() == null) {
            throw new UpstreamUnavailableException("Resposta incompleta do forecast");
        }
        return c;
    }

    private static <T> T call(Supplier<T> request) {
        try {
            return request.get();
        } catch (ResourceAccessException e) {
            throw isTimeout(e) ? new UpstreamTimeoutException(e) : new UpstreamUnavailableException(e);
        } catch (RestClientException e) {
            throw new UpstreamUnavailableException(e);
        }
    }

    private static boolean isTimeout(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause() == t ? null : t.getCause()) {
            if (t instanceof SocketTimeoutException || t instanceof HttpTimeoutException) {
                return true;
            }
        }
        return false;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GeocodingBody(List<GeocodingResult> results) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GeocodingResult(
            Long id,
            String name,
            @JsonProperty("feature_code") String featureCode,
            String admin2,
            String admin1,
            String country,
            Double latitude,
            Double longitude) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ForecastBody(Current current) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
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
}
