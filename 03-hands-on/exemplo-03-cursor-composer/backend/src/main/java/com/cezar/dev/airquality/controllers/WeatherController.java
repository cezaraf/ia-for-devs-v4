package com.cezar.dev.airquality.controllers;

import com.cezar.dev.airquality.dto.WeatherResponse;
import com.cezar.dev.airquality.service.OpenMeteoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final OpenMeteoService openMeteoService;

    public WeatherController(OpenMeteoService openMeteoService) {
        this.openMeteoService = openMeteoService;
    }

    @GetMapping
    public WeatherResponse getWeather(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude
    ) {
        boolean hasCity = city != null && !city.isBlank();
        boolean hasCoordinates = latitude != null && longitude != null;

        if (hasCity && hasCoordinates) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe apenas a cidade ou as coordenadas"
            );
        }

        if (hasCity) {
            return openMeteoService.getByCity(city);
        }

        if (hasCoordinates) {
            return openMeteoService.getByCoordinates(latitude, longitude);
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Informe a cidade ou as coordenadas (latitude e longitude)"
        );
    }
}