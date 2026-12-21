package com.cezar.dev.airquality.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/**
 * Testa o {@link OpenMeteoClient} com {@link MockRestServiceServer}: sucesso, JSON inválido,
 * 5xx → 502 e os dois tipos de timeout → 504. Nenhum teste chama a Open-Meteo real.
 */
class OpenMeteoClientTests {

    private static final String GEOCODING_SEARCH_URL =
            "https://geocoding.test/v1/search?name=Curitiba&count=10&language=pt&format=json";
    private static final String FORECAST_URL =
            "https://forecast.test/v1/forecast?latitude=-27.5&longitude=-48.5"
                    + "&current=temperature_2m,apparent_temperature,relative_humidity_2m,"
                    + "wind_speed_10m,wind_direction_10m,weather_code,is_day&timezone=auto";

    private MockRestServiceServer server;
    private OpenMeteoClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new OpenMeteoClient(builder, "https://geocoding.test", "https://forecast.test");
    }

    @Test
    void searchCitiesReturnsResultsOnSuccess() {
        server.expect(requestTo(GEOCODING_SEARCH_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                        {"results":[{"id":3448744,"name":"São José","feature_code":"PPLA2",\
                        "admin2":"São José","admin1":"Santa Catarina","country":"Brasil",\
                        "latitude":-27.61528,"longitude":-48.6275}]}""",
                        MediaType.APPLICATION_JSON));

        List<GeocodingResult> results = client.searchCities("Curitiba");

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().id()).isEqualTo(3448744);
        assertThat(results.getFirst().name()).isEqualTo("São José");
        assertThat(results.getFirst().featureCode()).isEqualTo("PPLA2");
        assertThat(results.getFirst().latitude()).isEqualTo(-27.61528);
        server.verify();
    }

    @Test
    void searchCitiesReturnsEmptyListWhenResultsIsAbsent() {
        server.expect(requestTo(GEOCODING_SEARCH_URL))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThat(client.searchCities("Curitiba")).isEmpty();
        server.verify();
    }

    @Test
    void searchCitiesThrowsUnavailableOnServerError() {
        server.expect(requestTo(GEOCODING_SEARCH_URL)).andRespond(withServerError());

        assertThatThrownBy(() -> client.searchCities("Curitiba"))
                .isInstanceOf(UpstreamUnavailableException.class);
        server.verify();
    }

    @Test
    void searchCitiesThrowsUnavailableOnInvalidJson() {
        server.expect(requestTo(GEOCODING_SEARCH_URL))
                .andRespond(withSuccess("{ not json", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.searchCities("Curitiba"))
                .isInstanceOf(UpstreamUnavailableException.class);
        server.verify();
    }

    @Test
    void searchCitiesThrowsTimeoutOnSocketTimeout() {
        server.expect(requestTo(GEOCODING_SEARCH_URL))
                .andRespond(withException(new SocketTimeoutException("Read timed out")));

        assertThatThrownBy(() -> client.searchCities("Curitiba"))
                .isInstanceOf(UpstreamTimeoutException.class);
        server.verify();
    }

    @Test
    void searchCitiesThrowsTimeoutOnHttpConnectTimeout() {
        server.expect(requestTo(GEOCODING_SEARCH_URL))
                .andRespond(withException(new HttpConnectTimeoutException("Connect timed out")));

        assertThatThrownBy(() -> client.searchCities("Curitiba"))
                .isInstanceOf(UpstreamTimeoutException.class);
        server.verify();
    }

    @Test
    void fetchForecastReturnsCurrentOnSuccess() {
        server.expect(requestTo(FORECAST_URL))
                .andRespond(withSuccess(
                        """
                        {"current":{"time":"2026-12-15T14:30","temperature_2m":23.4,\
                        "apparent_temperature":24.1,"relative_humidity_2m":65,"wind_speed_10m":11.9,\
                        "wind_direction_10m":50,"weather_code":61,"is_day":1}}""",
                        MediaType.APPLICATION_JSON));

        ForecastResponse response = client.fetchForecast(-27.5, -48.5);

        assertThat(response.current().time()).isEqualTo("2026-12-15T14:30");
        assertThat(response.current().temperature2m()).isEqualTo(23.4);
        assertThat(response.current().isDay()).isEqualTo(1);
        server.verify();
    }

    @Test
    void fetchForecastThrowsUnavailableWhenCurrentIsAbsent() {
        server.expect(requestTo(FORECAST_URL))
                .andRespond(withSuccess("{\"latitude\":-27.5,\"longitude\":-48.5}",
                        MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.fetchForecast(-27.5, -48.5))
                .isInstanceOf(UpstreamUnavailableException.class);
        server.verify();
    }

    @Test
    void fetchForecastThrowsUnavailableWhenRequiredFieldIsAbsent() {
        server.expect(requestTo(FORECAST_URL))
                .andRespond(withSuccess(
                        """
                        {"current":{"time":"2026-12-15T14:30","temperature_2m":23.4,\
                        "apparent_temperature":24.1,"relative_humidity_2m":65,"wind_speed_10m":11.9,\
                        "wind_direction_10m":50}}""",
                        MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.fetchForecast(-27.5, -48.5))
                .isInstanceOf(UpstreamUnavailableException.class);
        server.verify();
    }

    @Test
    void fetchForecastThrowsUnavailableOnServerError() {
        server.expect(requestTo(FORECAST_URL)).andRespond(withServerError());

        assertThatThrownBy(() -> client.fetchForecast(-27.5, -48.5))
                .isInstanceOf(UpstreamUnavailableException.class);
        server.verify();
    }

    @Test
    void fetchForecastThrowsUnavailableOnInvalidJson() {
        server.expect(requestTo(FORECAST_URL))
                .andRespond(withSuccess("[1, 2, 3", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.fetchForecast(-27.5, -48.5))
                .isInstanceOf(UpstreamUnavailableException.class);
        server.verify();
    }

    @Test
    void fetchForecastThrowsTimeoutOnHttpReadTimeout() {
        server.expect(requestTo(FORECAST_URL))
                .andRespond(withException(new java.net.http.HttpTimeoutException("Response timed out")));

        assertThatThrownBy(() -> client.fetchForecast(-27.5, -48.5))
                .isInstanceOf(UpstreamTimeoutException.class);
        server.verify();
    }
}
