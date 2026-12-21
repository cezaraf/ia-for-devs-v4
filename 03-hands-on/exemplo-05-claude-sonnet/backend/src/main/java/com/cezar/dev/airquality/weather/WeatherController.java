package com.cezar.dev.airquality.weather;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WeatherController {

    private final WeatherService service;

    public WeatherController(WeatherService service) {
        this.service = service;
    }

    @GetMapping("/api/cities")
    public List<CityResponse> cities(@RequestParam(required = false) String name) {
        return service.searchCities(name);
    }

    @GetMapping("/api/weather")
    public WeatherResponse weather(
            @RequestParam(required = false) String latitude,
            @RequestParam(required = false) String longitude) {
        return service.currentWeather(latitude, longitude);
    }
}
