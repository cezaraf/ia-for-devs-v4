package com.cezar.dev.airquality.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/**
 * Testa os mapeamentos do {@link WeatherService}: filtro PPL* (descartando aeroportos), limite de
 * 5, results ausente → [], validações, WMO dia/noite/código desconhecido e ponto cardeal.
 */
class WeatherServiceTests {

    private static final String GEOCODING_SEARCH_URL =
            "https://geocoding.test/v1/search?name=S%C3%A3o%20Jos%C3%A9&count=10&language=pt&format=json";
    private static final String FORECAST_URL =
            "https://forecast.test/v1/forecast?latitude=-27.5&longitude=-48.5"
                    + "&current=temperature_2m,apparent_temperature,relative_humidity_2m,"
                    + "wind_speed_10m,wind_direction_10m,weather_code,is_day&timezone=auto";

    private MockRestServiceServer server;
    private WeatherService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        OpenMeteoClient client = new OpenMeteoClient(builder, "https://geocoding.test",
                "https://forecast.test");
        service = new WeatherService(client);
    }

    @Test
    void findCitiesKeepsOnlyInhabitedPlacesDiscardingAirports() {
        server.expect(requestTo(GEOCODING_SEARCH_URL))
                .andRespond(withSuccess(
                        """
                        {"results":[
                        {"id":1,"name":"São José","feature_code":"AIRP","admin2":null,\
                        "admin1":"Santa Catarina","country":"Brasil","latitude":-27.6,"longitude":-48.6},
                        {"id":2,"name":"São José","feature_code":"PPLA2","admin2":"São José",\
                        "admin1":"Santa Catarina","country":"Brasil","latitude":-27.61,"longitude":-48.62},
                        {"id":3,"name":"São José","feature_code":"PPLX","admin2":"Braço do Norte",\
                        "admin1":"Santa Catarina","country":"Brasil","latitude":-28.21,"longitude":-49.16}]}""",
                        MediaType.APPLICATION_JSON));

        List<CityResponse> cities = service.findCities("  São José  ");

        assertThat(cities).hasSize(2);
        assertThat(cities).extracting(CityResponse::id).containsExactly(2L, 3L);
        assertThat(cities.getFirst().admin2()).isEqualTo("São José");
        assertThat(cities.getFirst().country()).isEqualTo("Brasil");
        server.verify();
    }

    @Test
    void findCitiesLimitsResultsToFive() {
        server.expect(requestTo(GEOCODING_SEARCH_URL))
                .andRespond(withSuccess(
                        """
                        {"results":[
                        {"id":1,"name":"A","feature_code":"PPL","latitude":1.0,"longitude":2.0},
                        {"id":2,"name":"B","feature_code":"PPLA","latitude":1.0,"longitude":2.0},
                        {"id":3,"name":"C","feature_code":"PPLA2","latitude":1.0,"longitude":2.0},
                        {"id":4,"name":"D","feature_code":"PPLA3","latitude":1.0,"longitude":2.0},
                        {"id":5,"name":"E","feature_code":"PPLA4","latitude":1.0,"longitude":2.0},
                        {"id":6,"name":"F","feature_code":"PPLA5","latitude":1.0,"longitude":2.0},
                        {"id":7,"name":"G","feature_code":"PPLC","latitude":1.0,"longitude":2.0}]}""",
                        MediaType.APPLICATION_JSON));

        List<CityResponse> cities = service.findCities("São José");

        assertThat(cities).hasSize(5);
        assertThat(cities).extracting(CityResponse::id).containsExactly(1L, 2L, 3L, 4L, 5L);
        server.verify();
    }

    @Test
    void findCitiesReturnsEmptyListWhenResultsIsAbsent() {
        server.expect(requestTo(GEOCODING_SEARCH_URL))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThat(service.findCities("São José")).isEmpty();
        server.verify();
    }

    @Test
    void findCitiesRejectsNameTooShort() {
        assertThatThrownBy(() -> service.findCities("a"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(WeatherService.NAME_DETAIL);
    }

    @Test
    void findCitiesRejectsBlankName() {
        assertThatThrownBy(() -> service.findCities("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(WeatherService.NAME_DETAIL);
    }

    @Test
    void findCitiesRejectsNullName() {
        assertThatThrownBy(() -> service.findCities(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(WeatherService.NAME_DETAIL);
    }

    @Test
    void findCitiesRejectsNameTooLong() {
        assertThatThrownBy(() -> service.findCities("a".repeat(101)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(WeatherService.NAME_DETAIL);
    }

    @Test
    void findWeatherMapsForecastFieldsToResponse() {
        server.expect(requestTo(FORECAST_URL))
                .andRespond(withSuccess(
                        """
                        {"current":{"time":"2026-12-15T14:30","temperature_2m":23.4,\
                        "apparent_temperature":24.1,"relative_humidity_2m":65,"wind_speed_10m":11.9,\
                        "wind_direction_10m":50,"weather_code":61,"is_day":1}}""",
                        MediaType.APPLICATION_JSON));

        WeatherResponse weather = service.findWeather(-27.5, -48.5);

        assertThat(weather.observedAt()).isEqualTo("2026-12-15T14:30");
        assertThat(weather.temperature()).isEqualTo(23.4);
        assertThat(weather.apparentTemperature()).isEqualTo(24.1);
        assertThat(weather.relativeHumidity()).isEqualTo(65);
        assertThat(weather.windSpeed()).isEqualTo(11.9);
        assertThat(weather.windDirectionCardinal()).isEqualTo("NE");
        assertThat(weather.weatherCode()).isEqualTo(61);
        assertThat(weather.description()).isEqualTo("Chuva fraca");
        assertThat(weather.icon()).isEqualTo("rainy");
        server.verify();
    }

    @Test
    void findWeatherMapsClearSkyDayAndNight() {
        server.expect(requestTo(FORECAST_URL))
                .andRespond(withSuccess(currentJson(0, 0, 0.0), MediaType.APPLICATION_JSON));
        server.expect(requestTo(FORECAST_URL))
                .andRespond(withSuccess(currentJson(0, 1, 0.0), MediaType.APPLICATION_JSON));

        WeatherResponse night = service.findWeather(-27.5, -48.5);
        assertThat(night.description()).isEqualTo("Céu limpo");
        assertThat(night.icon()).isEqualTo("bedtime");

        WeatherResponse day = service.findWeather(-27.5, -48.5);
        assertThat(day.description()).isEqualTo("Céu limpo");
        assertThat(day.icon()).isEqualTo("sunny");
        server.verify();
    }

    @Test
    void findWeatherMapsUnknownWeatherCode() {
        server.expect(requestTo(FORECAST_URL))
                .andRespond(withSuccess(currentJson(42, 1, 180.0), MediaType.APPLICATION_JSON));

        WeatherResponse weather = service.findWeather(-27.5, -48.5);

        assertThat(weather.description()).isEqualTo("Condição desconhecida");
        assertThat(weather.icon()).isEqualTo("cloud");
        server.verify();
    }

    @Test
    void findWeatherRejectsLatitudeOutOfRange() {
        assertThatThrownBy(() -> service.findWeather(91, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(WeatherService.COORDINATES_DETAIL);
    }

    @Test
    void findWeatherRejectsLongitudeOutOfRange() {
        assertThatThrownBy(() -> service.findWeather(0, -181))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(WeatherService.COORDINATES_DETAIL);
    }

    @Test
    void cardinalMapsDegreesToCompassPoints() {
        assertThat(WeatherService.cardinal(0)).isEqualTo("N");
        assertThat(WeatherService.cardinal(22.4)).isEqualTo("N");
        assertThat(WeatherService.cardinal(23)).isEqualTo("NE");
        assertThat(WeatherService.cardinal(90)).isEqualTo("L");
        assertThat(WeatherService.cardinal(135)).isEqualTo("SE");
        assertThat(WeatherService.cardinal(180)).isEqualTo("S");
        assertThat(WeatherService.cardinal(225)).isEqualTo("SO");
        assertThat(WeatherService.cardinal(270)).isEqualTo("O");
        assertThat(WeatherService.cardinal(315)).isEqualTo("NO");
        assertThat(WeatherService.cardinal(350)).isEqualTo("N");
        assertThat(WeatherService.cardinal(-45)).isEqualTo("NO");
    }

    private static String currentJson(int weatherCode, int isDay, double windDirection) {
        return """
                {"current":{"time":"2026-12-15T14:30","temperature_2m":23.4,\
                "apparent_temperature":24.1,"relative_humidity_2m":65,"wind_speed_10m":11.9,\
                "wind_direction_10m":%s,"weather_code":%s,"is_day":%s}}"""
                .formatted(windDirection, weatherCode, isDay);
    }
}
