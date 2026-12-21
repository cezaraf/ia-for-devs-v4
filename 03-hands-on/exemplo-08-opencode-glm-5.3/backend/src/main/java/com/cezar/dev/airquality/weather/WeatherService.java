package com.cezar.dev.airquality.weather;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class WeatherService {

    static final String NAME_INVALID_DETAIL = "O parâmetro 'name' deve ter entre 2 e 100 caracteres.";
    static final String COORDINATES_INVALID_DETAIL =
            "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.";

    private static final String[] CARDINALS = { "N", "NE", "L", "SE", "S", "SO", "O", "NO" };

    private final OpenMeteoClient openMeteoClient;

    public WeatherService(OpenMeteoClient openMeteoClient) {
        this.openMeteoClient = openMeteoClient;
    }

    public List<CityResponse> searchCities(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new IllegalArgumentException(NAME_INVALID_DETAIL);
        }
        return openMeteoClient.searchPlaces(trimmed).stream()
                .filter(place -> place.featureCode() != null && place.featureCode().startsWith("PPL"))
                .limit(5)
                .map(place -> new CityResponse(place.id(), place.name(), place.admin2(), place.admin1(),
                        place.country(), place.latitude(), place.longitude()))
                .toList();
    }

    public WeatherResponse currentWeather(String latitude, String longitude) {
        double lat = parseCoordinate(latitude, -90, 90);
        double lon = parseCoordinate(longitude, -180, 180);
        OpenMeteoClient.CurrentForecast current = openMeteoClient.currentForecast(lat, lon);
        WeatherCondition condition = WeatherCondition.fromCode(current.weatherCode());
        return new WeatherResponse(current.time(), current.temperature(), current.apparentTemperature(),
                current.relativeHumidity(), current.windSpeed(), cardinal(current.windDirectionDegrees()),
                current.weatherCode(), condition.description(), condition.icon(current.isDay()));
    }

    static String cardinal(double degrees) {
        return CARDINALS[(int) Math.round(degrees / 45.0) % CARDINALS.length];
    }

    private static double parseCoordinate(String raw, double min, double max) {
        double value;
        try {
            value = Double.parseDouble(raw);
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(COORDINATES_INVALID_DETAIL);
        }
        if (value < min || value > max) {
            throw new IllegalArgumentException(COORDINATES_INVALID_DETAIL);
        }
        return value;
    }
}
