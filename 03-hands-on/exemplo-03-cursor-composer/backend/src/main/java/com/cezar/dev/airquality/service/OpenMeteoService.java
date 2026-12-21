package com.cezar.dev.airquality.service;

import com.cezar.dev.airquality.dto.WeatherResponse;
import tools.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OpenMeteoService {

    private final RestClient restClient;

    public OpenMeteoService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    public WeatherResponse getByCity(String city) {
        var location = geocodeByName(city);
        return buildResponse(
                location,
                location.name(),
                location.country(),
                location.admin1(),
                null
        );
    }

    public WeatherResponse getByCoordinates(double latitude, double longitude) {
        var suggested = suggestCityFromTimezone(latitude, longitude);
        return buildResponse(
                new GeoLocation(suggested.name(), latitude, longitude, suggested.country(), suggested.admin1()),
                suggested.name() != null ? suggested.name() : "Localização atual",
                suggested.country(),
                suggested.admin1(),
                suggested.name()
        );
    }

    private WeatherResponse buildResponse(
            GeoLocation location,
            String displayCity,
            String country,
            String admin1,
            String suggestedCity
    ) {
        JsonNode forecast = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("api.open-meteo.com")
                        .path("/v1/forecast")
                        .queryParam("latitude", location.latitude())
                        .queryParam("longitude", location.longitude())
                        .queryParam("current", "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m")
                        .queryParam("timezone", "auto")
                        .build())
                .retrieve()
                .body(JsonNode.class);

        if (forecast == null || !forecast.has("current")) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Resposta inválida da API de clima");
        }

        JsonNode current = forecast.get("current");
        int weatherCode = current.get("weather_code").asInt();

        return new WeatherResponse(
                displayCity,
                country,
                admin1,
                forecast.get("latitude").asDouble(),
                forecast.get("longitude").asDouble(),
                current.get("time").asText(),
                current.get("temperature_2m").asDouble(),
                current.get("apparent_temperature").asDouble(),
                current.get("relative_humidity_2m").asInt(),
                current.get("wind_speed_10m").asDouble(),
                weatherCode,
                WeatherDescription.fromWmoCode(weatherCode),
                suggestedCity
        );
    }

    private GeoLocation geocodeByName(String city) {
        JsonNode body = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("geocoding-api.open-meteo.com")
                        .path("/v1/search")
                        .queryParam("name", city.trim())
                        .queryParam("count", 1)
                        .queryParam("language", "pt")
                        .queryParam("format", "json")
                        .build())
                .retrieve()
                .body(JsonNode.class);

        if (body == null || !body.has("results") || body.get("results").isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cidade não encontrada");
        }

        JsonNode result = body.get("results").get(0);
        return new GeoLocation(
                result.get("name").asText(),
                result.get("latitude").asDouble(),
                result.get("longitude").asDouble(),
                result.path("country").asText(null),
                result.path("admin1").asText(null)
        );
    }

    private GeoLocation suggestCityFromTimezone(double latitude, double longitude) {
        JsonNode forecast = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("api.open-meteo.com")
                        .path("/v1/forecast")
                        .queryParam("latitude", latitude)
                        .queryParam("longitude", longitude)
                        .queryParam("current", "temperature_2m")
                        .queryParam("timezone", "auto")
                        .build())
                .retrieve()
                .body(JsonNode.class);

        if (forecast == null || !forecast.has("timezone")) {
            return new GeoLocation(null, latitude, longitude, null, null);
        }

        String timezone = forecast.get("timezone").asText();
        int slash = timezone.lastIndexOf('/');
        if (slash < 0 || slash == timezone.length() - 1) {
            return new GeoLocation(null, latitude, longitude, null, null);
        }

        String guess = timezone.substring(slash + 1).replace('_', ' ');
        try {
            return geocodeByName(guess);
        } catch (ResponseStatusException ex) {
            return new GeoLocation(null, latitude, longitude, null, null);
        }
    }

    private record GeoLocation(String name, double latitude, double longitude, String country, String admin1) {
    }
}