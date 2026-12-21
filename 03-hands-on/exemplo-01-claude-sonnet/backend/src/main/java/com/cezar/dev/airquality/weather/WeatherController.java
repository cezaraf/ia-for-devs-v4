package com.cezar.dev.airquality.weather;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class WeatherController {

    private static final String GEO = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String FORECAST = "https://api.open-meteo.com/v1/forecast";

    private final RestClient http = RestClient.create();

    record Geo(List<Place> results) {}
    record Place(String name, String country, Double latitude, Double longitude) {}
    record Forecast(Current current) {}
    record Current(String time, Double temperature_2m, Double apparent_temperature,
                   Integer relative_humidity_2m, Double wind_speed_10m, Integer weather_code) {}
    public record WeatherResponse(String city, String country, double latitude, double longitude, Current current) {}

    /** City name, or lat+lon (browser geolocation). */
    @GetMapping("/api/weather")
    public WeatherResponse weather(@RequestParam(required = false) String city,
                                   @RequestParam(required = false) Double lat,
                                   @RequestParam(required = false) Double lon) {
        String name, country = null;
        if (lat != null && lon != null) {
            name = "Sua localização";
        } else if (city != null && !city.isBlank()) {
            Geo geo = call(() -> http.get()
                    .uri(GEO + "?name={n}&count=1&language=pt&format=json", city.trim())
                    .retrieve().body(Geo.class));
            if (geo == null || geo.results() == null || geo.results().isEmpty())
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cidade não encontrada");
            Place p = geo.results().get(0);
            name = p.name(); country = p.country(); lat = p.latitude(); lon = p.longitude();
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe city ou lat/lon");
        }
        double la = lat, lo = lon;
        Forecast f = call(() -> http.get()
                .uri(FORECAST + "?latitude={la}&longitude={lo}&timezone=auto&current="
                        + "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code", la, lo)
                .retrieve().body(Forecast.class));
        if (f == null || f.current() == null)
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Resposta inválida do provedor de clima");
        return new WeatherResponse(name, country, la, lo, f.current());
    }

    private static <T> T call(java.util.function.Supplier<T> s) {
        try {
            return s.get();
        } catch (org.springframework.web.client.RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Falha ao consultar provedor de clima");
        }
    }
}
