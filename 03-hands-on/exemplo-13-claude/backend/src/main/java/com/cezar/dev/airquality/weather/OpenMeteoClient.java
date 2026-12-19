package com.cezar.dev.airquality.weather;

import java.math.BigDecimal;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.List;
import java.util.function.Supplier;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OpenMeteoClient {
    private final RestClient client;
    private final String geocodingUrl;
    private final String forecastUrl;

    public OpenMeteoClient(RestClient.Builder builder,
            @Value("${openmeteo.geocoding.base-url}") String geocodingUrl,
            @Value("${openmeteo.forecast.base-url}") String forecastUrl) {
        this.client = builder.build();
        this.geocodingUrl = geocodingUrl;
        this.forecastUrl = forecastUrl;
    }

    public List<CityResponse> searchCities(String name) {
        GeocodingResponse response = call(() -> client.get().uri(geocodingUrl, b -> b.path("/v1/search")
                .queryParam("name", "{name}").queryParam("count", 10).queryParam("language", "pt")
                .queryParam("format", "json").build(name)).retrieve().body(GeocodingResponse.class));
        if (response == null) throw new UpstreamUnavailableException();
        if (response.results() == null) return List.of();
        return response.results().stream().filter(r -> r != null && r.featureCode() != null && r.featureCode().startsWith("PPL"))
                .map(r -> {
                    if (r.id() == null || r.name() == null || r.latitude() == null || r.longitude() == null)
                        throw new UpstreamUnavailableException();
                    return new CityResponse(r.id(), r.name(), r.admin2(), r.admin1(), r.country(), r.latitude(), r.longitude());
                }).limit(5).toList();
    }

    public CurrentConditions fetchCurrent(double latitude, double longitude) {
        ForecastResponse response = call(() -> client.get().uri(forecastUrl, b -> b.path("/v1/forecast")
                .queryParam("latitude", "{lat}").queryParam("longitude", "{lon}")
                .queryParam("current", "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,wind_direction_10m,weather_code,is_day")
                .queryParam("timezone", "auto").build(BigDecimal.valueOf(latitude).toPlainString(), BigDecimal.valueOf(longitude).toPlainString()))
                .retrieve().body(ForecastResponse.class));
        if (response == null || response.current() == null) throw new UpstreamUnavailableException();
        Current c = response.current();
        if (c.time() == null || c.temperature() == null || c.apparentTemperature() == null || c.relativeHumidity() == null
                || c.windSpeed() == null || c.windDirection() == null || c.weatherCode() == null || c.isDay() == null)
            throw new UpstreamUnavailableException();
        return new CurrentConditions(c.time(), c.temperature(), c.apparentTemperature(), c.relativeHumidity(), c.windSpeed(), c.windDirection(), c.weatherCode(), c.isDay() == 1);
    }

    private <T> T call(Supplier<T> action) {
        try { return action.get(); }
        catch (ResourceAccessException e) {
            for (Throwable cause = e; cause != null; cause = cause.getCause()) {
                if (cause instanceof SocketTimeoutException || cause instanceof HttpTimeoutException) throw new UpstreamTimeoutException();
            }
            throw new UpstreamUnavailableException();
        } catch (RestClientException e) { throw new UpstreamUnavailableException(); }
    }

    public record CurrentConditions(String time, double temperature, double apparentTemperature, int relativeHumidity,
                                    double windSpeed, double windDirection, int weatherCode, boolean day) {}
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeocodingResponse(List<GeocodingResult> results) {}
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeocodingResult(Long id, String name, String admin2, String admin1, String country, Double latitude,
                                   Double longitude, @JsonProperty("feature_code") String featureCode) {}
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ForecastResponse(Current current) {}
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Current(String time, @JsonProperty("temperature_2m") Double temperature,
            @JsonProperty("apparent_temperature") Double apparentTemperature,
            @JsonProperty("relative_humidity_2m") Integer relativeHumidity,
            @JsonProperty("wind_speed_10m") Double windSpeed, @JsonProperty("wind_direction_10m") Double windDirection,
            @JsonProperty("weather_code") Integer weatherCode, @JsonProperty("is_day") Integer isDay) {}
}
