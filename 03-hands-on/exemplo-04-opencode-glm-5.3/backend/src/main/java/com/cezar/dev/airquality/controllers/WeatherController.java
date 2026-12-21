package com.cezar.dev.airquality.controllers;

import com.cezar.dev.airquality.dto.WeatherResponse;
import com.cezar.dev.airquality.services.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de clima consumido pelo frontend.
 *
 * <p>Aceita either o nome de uma cidade ({@code ?city=...}) ou coordenadas
 * ({@code ?lat=...&lon=...}, usados pela geolocalização do navegador).</p>
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public WeatherResponse getWeather(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon) {
        if (city != null && !city.isBlank()) {
            return weatherService.getWeatherByCity(city.trim());
        }
        if (lat != null && lon != null) {
            return weatherService.getWeatherByCoordinates(lat, lon);
        }
        throw new IllegalArgumentException("Informe o parâmetro 'city' ou os parâmetros 'lat' e 'lon'.");
    }
}
