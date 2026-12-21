package com.cezar.dev.airquality.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/**
 * Testes de {@link OpenMeteoClient} e {@link WeatherService} com
 * {@link MockRestServiceServer}: nenhum teste chama a Open-Meteo real.
 */
class WeatherServiceTest {

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final WeatherService service = new WeatherService(
            new OpenMeteoClient(builder, "https://geocoding.test", "https://forecast.test"));

    private static final String GEOCODING_SAO_JOSE = """
            {
              "results": [
                { "id": 3448744, "name": "São José", "feature_code": "PPL", "admin2": "São José",
                  "admin1": "Santa Catarina", "country": "Brasil",
                  "latitude": -27.61528, "longitude": -48.6275 },
                { "id": 3448742, "name": "São José", "feature_code": "PPL", "admin2": "Braço do Norte",
                  "admin1": "Santa Catarina", "country": "Brasil",
                  "latitude": -28.21344, "longitude": -49.16383 },
                { "id": 3412001, "name": "São José Airport", "feature_code": "AIRP", "admin2": null,
                  "admin1": "Santa Catarina", "country": "Brasil",
                  "latitude": -27.5, "longitude": -48.7 }
              ]
            }
            """;

    private static org.springframework.test.web.client.RequestMatcher pathIs(String expectedPath) {
        return request -> assertThat(request.getURI().getPath()).isEqualTo(expectedPath);
    }

    private static String forecastJson(int weatherCode, int isDay) {
        return """
                {
                  "current": {
                    "time": "2026-12-15T14:30",
                    "temperature_2m": 23.4,
                    "apparent_temperature": 24.1,
                    "relative_humidity_2m": 65,
                    "wind_speed_10m": 11.9,
                    "wind_direction_10m": 45,
                    "weather_code": %d,
                    "is_day": %d
                  }
                }
                """.formatted(weatherCode, isDay);
    }

    @Test
    void searchCitiesFiltersAirportsAndKeepsApiOrder() {
        server.expect(pathIs("/v1/search")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(GEOCODING_SAO_JOSE, MediaType.APPLICATION_JSON));

        List<CityResponse> cities = service.searchCities("São José");

        assertThat(cities).hasSize(2);
        assertThat(cities.get(0).id()).isEqualTo(3448744L);
        assertThat(cities.get(0).name()).isEqualTo("São José");
        assertThat(cities.get(0).admin2()).isEqualTo("São José");
        assertThat(cities.get(1).admin2()).isEqualTo("Braço do Norte");
        server.verify();
    }

    @Test
    void searchCitiesLimitsToFiveCandidates() {
        StringBuilder results = new StringBuilder("{\"results\":[");
        for (int i = 1; i <= 8; i++) {
            if (i > 1) {
                results.append(',');
            }
            results.append("{\"id\":").append(i).append(",\"name\":\"Cidade").append(i)
                    .append("\",\"feature_code\":\"PPL\",\"admin2\":null,\"admin1\":\"UF\",")
                    .append("\"country\":\"Brasil\",\"latitude\":1,\"longitude\":2}");
        }
        results.append("]}");
        server.expect(pathIs("/v1/search"))
                .andRespond(withSuccess(results.toString(), MediaType.APPLICATION_JSON));

        List<CityResponse> cities = service.searchCities("Cidade");

        assertThat(cities).hasSize(5);
        assertThat(cities).allSatisfy(city -> assertThat(city.admin1()).isEqualTo("UF"));
        server.verify();
    }

    @Test
    void searchCitiesWithoutResultsReturnsEmptyList() {
        server.expect(pathIs("/v1/search"))
                .andRespond(withSuccess("{\"generationtime_ms\":0.5}", MediaType.APPLICATION_JSON));

        assertThat(service.searchCities("Xyzwq")).isEmpty();
        server.verify();
    }

    @Test
    void searchCitiesInvalidatesShortNameBeforeAnyRequest() {
        assertThatThrownBy(() -> service.searchCities("a"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(WeatherService.NAME_INVALID_DETAIL);
        server.verify();
    }

    @Test
    void geocodingServerErrorMapsTo502Exception() {
        server.expect(pathIs("/v1/search")).andRespond(withServerError());

        assertThatThrownBy(() -> service.searchCities("Curitiba"))
                .isInstanceOf(UpstreamUnavailableException.class);
        server.verify();
    }

    @Test
    void geocodingInvalidJsonMapsTo502Exception() {
        server.expect(pathIs("/v1/search"))
                .andRespond(withSuccess("not-json", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> service.searchCities("Curitiba"))
                .isInstanceOf(UpstreamUnavailableException.class);
        server.verify();
    }

    @Test
    void geocodingReadTimeoutMapsTo504Exception() {
        server.expect(pathIs("/v1/search"))
                .andRespond(withException(new SocketTimeoutException("Read timeout")));

        assertThatThrownBy(() -> service.searchCities("Curitiba"))
                .isInstanceOf(UpstreamTimeoutException.class);
        server.verify();
    }

    @Test
    void geocodingConnectTimeoutMapsTo504Exception() {
        server.expect(pathIs("/v1/search"))
                .andRespond(withException(new HttpConnectTimeoutException("Connect timeout")));

        assertThatThrownBy(() -> service.searchCities("Curitiba"))
                .isInstanceOf(UpstreamTimeoutException.class);
        server.verify();
    }

    @Test
    void currentWeatherMapsWmoCodeDayIconAndCardinal() {
        server.expect(pathIs("/v1/forecast"))
                .andRespond(withSuccess(forecastJson(61, 1), MediaType.APPLICATION_JSON));

        WeatherResponse weather = service.currentWeather("-27.6", "-48.6");

        assertThat(weather.description()).isEqualTo("Chuva fraca");
        assertThat(weather.icon()).isEqualTo("rainy");
        assertThat(weather.windDirectionCardinal()).isEqualTo("NE");
        assertThat(weather.observedAt()).isEqualTo("2026-12-15T14:30");
        server.verify();
    }

    @Test
    void currentWeatherMapsNightIconForClearSky() {
        server.expect(pathIs("/v1/forecast"))
                .andRespond(withSuccess(forecastJson(0, 0), MediaType.APPLICATION_JSON));

        WeatherResponse weather = service.currentWeather("10", "20");

        assertThat(weather.description()).isEqualTo("Céu limpo");
        assertThat(weather.icon()).isEqualTo("bedtime");
        server.verify();
    }

    @Test
    void currentWeatherUnknownCodeFallsBackToCloud() {
        server.expect(pathIs("/v1/forecast"))
                .andRespond(withSuccess(forecastJson(1234, 1), MediaType.APPLICATION_JSON));

        WeatherResponse weather = service.currentWeather("10", "20");

        assertThat(weather.description()).isEqualTo("Condição desconhecida");
        assertThat(weather.icon()).isEqualTo("cloud");
        server.verify();
    }

    @Test
    void forecastInvalidCoordinatesRejectedBeforeRequest() {
        assertThatThrownBy(() -> service.currentWeather("91", "0"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(WeatherService.COORDINATES_INVALID_DETAIL);
        assertThatThrownBy(() -> service.currentWeather("10", "abc"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(WeatherService.COORDINATES_INVALID_DETAIL);
        assertThatThrownBy(() -> service.currentWeather(null, "0"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(WeatherService.COORDINATES_INVALID_DETAIL);
        server.verify();
    }

    @Test
    void forecastUpstreamFailureMapsTo502Exception() {
        server.expect(pathIs("/v1/forecast")).andRespond(withServerError());

        assertThatThrownBy(() -> service.currentWeather("10", "20"))
                .isInstanceOf(UpstreamUnavailableException.class);
        server.verify();
    }

    @Test
    void forecastMissingCurrentObjectMapsTo502Exception() {
        server.expect(pathIs("/v1/forecast"))
                .andRespond(withSuccess("{\"latitude\":10}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> service.currentWeather("10", "20"))
                .isInstanceOf(UpstreamUnavailableException.class);
        server.verify();
    }

    @Test
    void cardinalDirectionCoversAllOctants() {
        assertThat(WeatherService.cardinal(0)).isEqualTo("N");
        assertThat(WeatherService.cardinal(45)).isEqualTo("NE");
        assertThat(WeatherService.cardinal(90)).isEqualTo("L");
        assertThat(WeatherService.cardinal(135)).isEqualTo("SE");
        assertThat(WeatherService.cardinal(180)).isEqualTo("S");
        assertThat(WeatherService.cardinal(225)).isEqualTo("SO");
        assertThat(WeatherService.cardinal(270)).isEqualTo("O");
        assertThat(WeatherService.cardinal(315)).isEqualTo("NO");
        assertThat(WeatherService.cardinal(350)).isEqualTo("N");
    }
}
