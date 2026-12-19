package com.cezar.dev.airquality.weather;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WeatherService {
    private static final String[] CARDINALS = {"N", "NE", "L", "SE", "S", "SO", "O", "NO"};

    private static final Pattern NUMBER = Pattern.compile("[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?");

    private static final String NAME_ERROR = "O parâmetro 'name' deve ter entre 2 e 100 caracteres.";
    private static final String COORDS_ERROR =
            "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.";

    private final OpenMeteoClient client;

    public WeatherService(OpenMeteoClient client) {
        this.client = client;
    }

    public List<CityResponse> searchCities(String name) {
        String term = name == null ? "" : name.trim();
        if (term.length() < 2 || term.length() > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, NAME_ERROR);
        return client.searchCities(term);
    }

    public WeatherResponse getWeather(String latitude, String longitude) {
        double lat = parse(latitude, 90);
        double lon = parse(longitude, 180);
        return toResponse(client.fetchCurrent(lat, lon));
    }

    private static double parse(String value, double limit) {
        try {
            String t = value.trim();
            if (t.length() <= 32 && NUMBER.matcher(t).matches()) { // limite evita backtracking; rejeita sufixos (10d), hex, NaN e infinitos
                double v = Double.parseDouble(t);
                if (v >= -limit && v <= limit) return v;
            }
        } catch (NullPointerException | NumberFormatException ignored) {
            // cai no 400 abaixo
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, COORDS_ERROR);
    }

    static WeatherResponse toResponse(OpenMeteoClient.CurrentConditions c) {
        if (!(c.windDirection() >= 0 && c.windDirection() <= 360)) throw new UpstreamUnavailableException(); // BR-014
        WeatherCondition condition = WeatherCondition.fromCode(c.weatherCode());
        return new WeatherResponse(c.time(), c.temperature(), c.apparentTemperature(), c.relativeHumidity(),
                c.windSpeed(), toCardinal(c.windDirection()), c.weatherCode(), condition.description(),
                condition.icon(c.day()));
    }

    static String toCardinal(double degrees) {
        return CARDINALS[(int) (Math.round(degrees / 45) % 8)];
    }
}
