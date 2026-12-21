package com.cezar.dev.airquality.weather;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WeatherService {

    static final String CITIES_DETAIL = "O parâmetro 'name' deve ter entre 2 e 100 caracteres.";
    static final String COORDS_DETAIL =
            "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.";
    private static final String[] CARDINALS = {"N", "NE", "L", "SE", "S", "SO", "O", "NO"};

    private final OpenMeteoClient client;

    public WeatherService(OpenMeteoClient client) {
        this.client = client;
    }

    public List<CityResponse> searchCities(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, CITIES_DETAIL);
        }
        return client.searchCities(trimmed);
    }

    public WeatherResponse currentWeather(String latitude, String longitude) {
        double lat = parse(latitude, 90);
        double lon = parse(longitude, 180);
        OpenMeteoClient.Current c = client.currentWeather(lat, lon);
        WeatherCondition condition = WeatherCondition.fromCode(c.weatherCode());
        return new WeatherResponse(
                c.time(),
                c.temperature(),
                c.apparentTemperature(),
                c.relativeHumidity(),
                c.windSpeed(),
                cardinal(c.windDirection()),
                c.weatherCode(),
                condition.description(),
                condition.icon(c.isDay() == 1));
    }

    static String cardinal(double degrees) {
        return CARDINALS[(int) Math.floorMod(Math.round(degrees / 45), 8L)];
    }

    private static double parse(String value, double limit) {
        try {
            double v = Double.parseDouble(value.trim());
            if (v >= -limit && v <= limit) {
                return v;
            }
        } catch (NumberFormatException | NullPointerException ignored) {
            // cai no 400 abaixo
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, COORDS_DETAIL);
    }
}
