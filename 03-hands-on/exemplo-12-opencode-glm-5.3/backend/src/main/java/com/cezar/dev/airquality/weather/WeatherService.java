package com.cezar.dev.airquality.weather;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Valida as entradas, orquestra as chamadas ao {@link OpenMeteoClient} e mapeia os dados externos
 * para os DTOs de resposta (código WMO + dia/noite → descrição/ícone; graus → ponto cardeal).
 */
@Service
public class WeatherService {

    static final String NAME_DETAIL = "O parâmetro 'name' deve ter entre 2 e 100 caracteres.";
    static final String COORDINATES_DETAIL =
            "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.";

    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_CITIES = 5;
    private static final String[] CARDINALS = {"N", "NE", "L", "SE", "S", "SO", "O", "NO"};

    private final OpenMeteoClient openMeteoClient;

    public WeatherService(OpenMeteoClient openMeteoClient) {
        this.openMeteoClient = openMeteoClient;
    }

    public List<CityResponse> findCities(String name) {
        String trimmedName = name == null ? "" : name.trim();
        if (trimmedName.length() < MIN_NAME_LENGTH || trimmedName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(NAME_DETAIL);
        }
        return openMeteoClient.searchCities(trimmedName).stream()
                .filter(result -> result.featureCode() != null && result.featureCode().startsWith("PPL"))
                .limit(MAX_CITIES)
                .map(result -> new CityResponse(result.id(), result.name(), result.admin2(),
                        result.admin1(), result.country(), result.latitude(), result.longitude()))
                .toList();
    }

    public WeatherResponse findWeather(double latitude, double longitude) {
        if (!isValidLatitude(latitude) || !isValidLongitude(longitude)) {
            throw new IllegalArgumentException(COORDINATES_DETAIL);
        }
        ForecastResponse.Current current = openMeteoClient.fetchForecast(latitude, longitude).current();
        WeatherCondition condition = WeatherCondition.fromCode(current.weatherCode());
        boolean isDay = current.isDay() != null && current.isDay() == 1;
        return new WeatherResponse(current.time(), current.temperature2m(), current.apparentTemperature(),
                current.relativeHumidity2m(), current.windSpeed10m(), cardinal(current.windDirection10m()),
                current.weatherCode(), condition.description(), condition.icon(isDay));
    }

    static String cardinal(double degrees) {
        int index = Math.floorMod(Math.round(degrees / 45.0), CARDINALS.length);
        return CARDINALS[index];
    }

    private static boolean isValidLatitude(double latitude) {
        return Double.isFinite(latitude) && latitude >= -90 && latitude <= 90;
    }

    private static boolean isValidLongitude(double longitude) {
        return Double.isFinite(longitude) && longitude >= -180 && longitude <= 180;
    }
}
