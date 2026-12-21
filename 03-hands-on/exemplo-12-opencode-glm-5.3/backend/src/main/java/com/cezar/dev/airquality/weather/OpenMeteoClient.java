package com.cezar.dev.airquality.weather;

import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Única classe que conhece as URLs e o JSON da Open-Meteo (Geocoding e Forecast). Traduz falhas
 * upstream em {@link UpstreamUnavailableException} (502) e {@link UpstreamTimeoutException} (504).
 */
@Component
public class OpenMeteoClient {

    private static final String GEOCODING_SEARCH_PATH = "/v1/search";
    private static final String FORECAST_PATH = "/v1/forecast";
    private static final String CURRENT_VARIABLES =
            "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,"
                    + "wind_direction_10m,weather_code,is_day";

    private final RestClient restClient;
    private final String geocodingBaseUrl;
    private final String forecastBaseUrl;

    public OpenMeteoClient(
            RestClient.Builder restClientBuilder,
            @Value("${openmeteo.geocoding.base-url}") String geocodingBaseUrl,
            @Value("${openmeteo.forecast.base-url}") String forecastBaseUrl) {
        this.restClient = restClientBuilder.build();
        this.geocodingBaseUrl = geocodingBaseUrl;
        this.forecastBaseUrl = forecastBaseUrl;
    }

    public List<GeocodingResult> searchCities(String name) {
        URI uri = UriComponentsBuilder.fromUriString(geocodingBaseUrl)
                .path(GEOCODING_SEARCH_PATH)
                .queryParam("name", name)
                .queryParam("count", 10)
                .queryParam("language", "pt")
                .queryParam("format", "json")
                .encode()
                .build()
                .toUri();
        try {
            GeocodingSearchResponse response = restClient.get()
                    .uri(uri)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(GeocodingSearchResponse.class);
            if (response == null || response.results() == null) {
                return List.of();
            }
            return response.results();
        } catch (ResourceAccessException exception) {
            if (isTimeout(exception)) {
                throw new UpstreamTimeoutException("Open-Meteo (geocoding) não respondeu a tempo");
            }
            throw new UpstreamUnavailableException("Open-Meteo (geocoding) indisponível");
        } catch (RestClientException exception) {
            throw new UpstreamUnavailableException("Open-Meteo (geocoding) indisponível");
        }
    }

    public ForecastResponse fetchForecast(double latitude, double longitude) {
        URI uri = UriComponentsBuilder.fromUriString(forecastBaseUrl)
                .path(FORECAST_PATH)
                .queryParam("latitude", latitude)
                .queryParam("longitude", longitude)
                .queryParam("current", CURRENT_VARIABLES)
                .queryParam("timezone", "auto")
                .encode()
                .build()
                .toUri();
        try {
            ForecastResponse response = restClient.get()
                    .uri(uri)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(ForecastResponse.class);
            if (response == null || !hasRequiredFields(response.current())) {
                throw new UpstreamUnavailableException("Open-Meteo (forecast) indisponível");
            }
            return response;
        } catch (ResourceAccessException exception) {
            if (isTimeout(exception)) {
                throw new UpstreamTimeoutException("Open-Meteo (forecast) não respondeu a tempo");
            }
            throw new UpstreamUnavailableException("Open-Meteo (forecast) indisponível");
        } catch (RestClientException exception) {
            throw new UpstreamUnavailableException("Open-Meteo (forecast) indisponível");
        }
    }

    private static boolean hasRequiredFields(ForecastResponse.Current current) {
        return current != null
                && current.time() != null
                && current.temperature2m() != null
                && current.apparentTemperature() != null
                && current.relativeHumidity2m() != null
                && current.windSpeed10m() != null
                && current.windDirection10m() != null
                && current.weatherCode() != null
                && current.isDay() != null;
    }

    private static boolean isTimeout(Throwable exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof SocketTimeoutException || current instanceof HttpTimeoutException) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
