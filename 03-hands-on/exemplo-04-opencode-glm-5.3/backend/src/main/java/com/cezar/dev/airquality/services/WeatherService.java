package com.cezar.dev.airquality.services;

import com.cezar.dev.airquality.dto.WeatherResponse;
import com.cezar.dev.airquality.exceptions.CityNotFoundException;
import com.cezar.dev.airquality.exceptions.WeatherServiceException;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Serviço que consulta a API Open-Meteo (geocoding + forecast) e devolve o clima
 * atual consolidado em um único DTO.
 *
 * @see <a href="https://open-meteo.com/en/docs">Open-Meteo docs</a>
 */
@Service
public class WeatherService {

    private static final String GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search"
            + "?name={name}&count=1&language=pt&format=json";

    private static final String FORECAST_URL = "https://api.open-meteo.com/v1/forecast"
            + "?latitude={latitude}&longitude={longitude}"
            + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,"
            + "is_day,precipitation,weather_code,wind_speed_10m"
            + "&timezone=auto";

    private final RestClient restClient;

    public WeatherService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    /**
     * Converte o nome de uma cidade em coordenadas (geocoding) e busca o clima atual.
     */
    public WeatherResponse getWeatherByCity(String city) {
        GeoSearchResponse search = call(
                () -> restClient.get().uri(GEOCODING_URL, Map.of("name", city))
                        .retrieve().body(GeoSearchResponse.class),
                "geocoding");

        if (search == null || search.results() == null || search.results().isEmpty()) {
            throw new CityNotFoundException("Cidade não encontrada: " + city);
        }

        GeoResult location = search.results().getFirst();
        return getWeatherByCoordinatesInternal(location, location.name());
    }

    /**
     * Busca o clima atual a partir de coordenadas (usado pela geolocalização do navegador).
     */
    public WeatherResponse getWeatherByCoordinates(double latitude, double longitude) {
        GeoResult location = new GeoResult(null, null, null, latitude, longitude);
        return getWeatherByCoordinatesInternal(location, null);
    }

    private WeatherResponse getWeatherByCoordinatesInternal(GeoResult location, String displayName) {
        ForecastResponse forecast = call(
                () -> restClient.get()
                        .uri(FORECAST_URL, location.latitude(), location.longitude())
                        .retrieve().body(ForecastResponse.class),
                "forecast");

        if (forecast == null || forecast.current() == null) {
            throw new WeatherServiceException("Resposta inesperada da API de previsão do tempo", null);
        }

        Current current = forecast.current();
        return new WeatherResponse(
                displayName,
                location.admin1(),
                location.country(),
                location.latitude(),
                location.longitude(),
                current.temperature(),
                current.apparentTemperature(),
                current.humidity(),
                current.precipitation(),
                current.windSpeed(),
                current.weatherCode(),
                describe(current.weatherCode()),
                current.isDay() == 1,
                current.time());
    }

    private <T> T call(ExternalCall<T> call, String apiName) {
        try {
            return call.execute();
        } catch (RestClientException ex) {
            throw new WeatherServiceException("Falha ao consultar a API de " + apiName + ": " + ex.getMessage(), ex);
        }
    }

    @FunctionalInterface
    private interface ExternalCall<T> {
        T execute();
    }

    /** Descrição em português dos códigos de clima WMO usados pela Open-Meteo. */
    private static String describe(int weatherCode) {
        return switch (weatherCode) {
            case 0 -> "Céu limpo";
            case 1 -> "Predominantemente limpo";
            case 2 -> "Parcialmente nublado";
            case 3 -> "Nublado";
            case 45 -> "Neblina";
            case 48 -> "Neblina com depósito de geada";
            case 51 -> "Garoa leve";
            case 53 -> "Garoa moderada";
            case 55 -> "Garoa intensa";
            case 56 -> "Garoa congelante leve";
            case 57 -> "Garoa congelante intensa";
            case 61 -> "Chuva leve";
            case 63 -> "Chuva moderada";
            case 65 -> "Chuva forte";
            case 66 -> "Chuva congelante leve";
            case 67 -> "Chuva congelante forte";
            case 71 -> "Neve leve";
            case 73 -> "Neve moderada";
            case 75 -> "Neve forte";
            case 77 -> "Grãos de neve";
            case 80 -> "Pancadas de chuva leves";
            case 81 -> "Pancadas de chuva moderadas";
            case 82 -> "Pancadas de chuva violentas";
            case 85 -> "Pancadas de neve leves";
            case 86 -> "Pancadas de neve fortes";
            case 95 -> "Tempestade";
            case 96 -> "Tempestade com granizo leve";
            case 99 -> "Tempestade com granizo forte";
            default -> "Condição desconhecida";
        };
    }

    // ---------------------------------------------------------------------
    // DTOs internos que espelham os payloads da Open-Meteo
    // ---------------------------------------------------------------------

    private record GeoSearchResponse(List<GeoResult> results) {
    }

    private record GeoResult(String name, String admin1, String country, double latitude, double longitude) {
    }

    private record ForecastResponse(Current current) {
    }

    private record Current(
            String time,
            @JsonProperty("temperature_2m") double temperature,
            @JsonProperty("relative_humidity_2m") int humidity,
            @JsonProperty("apparent_temperature") double apparentTemperature,
            @JsonProperty("is_day") int isDay,
            @JsonProperty("precipitation") double precipitation,
            @JsonProperty("weather_code") int weatherCode,
            @JsonProperty("wind_speed_10m") double windSpeed) {
    }
}
