package com.cezar.dev.airquality.weather;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class WeatherController {

	private final WeatherService weatherService;

	public WeatherController(WeatherService weatherService) {
		this.weatherService = weatherService;
	}

	@GetMapping("/cities")
	public List<CityResponse> searchCities(@RequestParam(required = false) String name) {
		return weatherService.searchCities(name);
	}

	@GetMapping("/weather")
	public WeatherResponse getWeather(
			@RequestParam(required = false) String latitude,
			@RequestParam(required = false) String longitude) {
		return weatherService.getWeather(latitude, longitude);
	}
}