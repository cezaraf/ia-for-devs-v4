package com.cezar.dev.airquality.controllers;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class WeatherController {
    private final RestClient client = RestClient.create();

    record Location(String name, String admin1, String country, double latitude, double longitude) {}
    record Geocoding(List<Location> results) {}
    record Current(String time, double temperature_2m, double relative_humidity_2m,
                   double apparent_temperature, double wind_speed_10m, int weather_code) {}
    record Forecast(Current current) {}
    record Weather(Location location, Current current) {}

    @GetMapping("/api/weather")
    Weather weather(@RequestParam String city) {
        if (city.isBlank() || city.trim().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe uma cidade válida.");
        }
        try {
            Geocoding geo = client.get().uri("https://geocoding-api.open-meteo.com/v1/search?name={city}&count=1&language=pt&format=json", city.trim())
                    .retrieve().body(Geocoding.class);
            if (geo == null || geo.results() == null || geo.results().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cidade não encontrada.");
            }
            Location location = geo.results().getFirst();
            Forecast forecast = client.get().uri("https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,relative_humidity_2m,apparent_temperature,wind_speed_10m,weather_code&timezone=auto", location.latitude(), location.longitude())
                    .retrieve().body(Forecast.class);
            if (forecast == null || forecast.current() == null) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Dados de clima indisponíveis.");
            return new Weather(location, forecast.current());
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Serviço de clima indisponível.", ex);
        }
    }
}
