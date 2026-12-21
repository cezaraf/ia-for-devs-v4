package com.cezar.dev.airquality.weather;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/api/cities")
    public List<CityResponse> cities(@RequestParam(name = "name", required = false) String name) {
        return weatherService.searchCities(name);
    }

    @GetMapping("/api/weather")
    public WeatherResponse weather(
            @RequestParam(name = "latitude", required = false) String latitude,
            @RequestParam(name = "longitude", required = false) String longitude) {
        return weatherService.currentWeather(latitude, longitude);
    }
}
