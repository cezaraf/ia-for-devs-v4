package com.cezar.dev.airquality.weather;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Só recebe os parâmetros e delega ao {@link WeatherService}.
 */
@RestController
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/api/cities")
    public List<CityResponse> cities(@RequestParam String name) {
        return weatherService.findCities(name);
    }

    @GetMapping("/api/weather")
    public WeatherResponse weather(@RequestParam double latitude, @RequestParam double longitude) {
        return weatherService.findWeather(latitude, longitude);
    }
}
