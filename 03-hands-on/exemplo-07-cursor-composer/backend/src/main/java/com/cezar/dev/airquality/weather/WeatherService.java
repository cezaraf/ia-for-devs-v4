package com.cezar.dev.airquality.weather;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class WeatherService {

	private static final String NAME_VALIDATION_DETAIL =
			"O parâmetro 'name' deve ter entre 2 e 100 caracteres.";
	private static final String COORDINATES_VALIDATION_DETAIL =
			"Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.";

	private final OpenMeteoClient openMeteoClient;

	public WeatherService(OpenMeteoClient openMeteoClient) {
		this.openMeteoClient = openMeteoClient;
	}

	public List<CityResponse> searchCities(String name) {
		String trimmed = validateAndTrimName(name);
		return openMeteoClient.searchCities(trimmed);
	}

	public WeatherResponse getWeather(String latitude, String longitude) {
		double lat = parseCoordinate(latitude, -90, 90);
		double lon = parseCoordinate(longitude, -180, 180);
		OpenMeteoClient.OpenMeteoCurrent current = openMeteoClient.fetchCurrentWeather(lat, lon);
		WeatherCondition.ConditionInfo condition =
				WeatherCondition.fromCode(current.weatherCode(), current.isDay());
		return new WeatherResponse(
				current.time(),
				current.temperature2m(),
				current.apparentTemperature(),
				current.relativeHumidity(),
				current.windSpeed(),
				WeatherCondition.windDirectionCardinal(current.windDirection()),
				current.weatherCode(),
				condition.description(),
				condition.icon());
	}

	private String validateAndTrimName(String name) {
		if (name == null) {
			throw new InvalidWeatherRequestException(NAME_VALIDATION_DETAIL);
		}
		String trimmed = name.trim();
		if (trimmed.length() < 2 || trimmed.length() > 100) {
			throw new InvalidWeatherRequestException(NAME_VALIDATION_DETAIL);
		}
		return trimmed;
	}

	private double parseCoordinate(String value, double min, double max) {
		if (value == null || value.isBlank()) {
			throw new InvalidWeatherRequestException(COORDINATES_VALIDATION_DETAIL);
		}
		try {
			double parsed = Double.parseDouble(value);
			if (parsed < min || parsed > max) {
				throw new InvalidWeatherRequestException(COORDINATES_VALIDATION_DETAIL);
			}
			return parsed;
		}
		catch (NumberFormatException ex) {
			throw new InvalidWeatherRequestException(COORDINATES_VALIDATION_DETAIL);
		}
	}
}