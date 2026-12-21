package com.cezar.dev.airquality.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class OpenMeteoClientTest {

    private static final String GEO = "http://geo.test";
    private static final String FC = "http://fc.test";

    private MockRestServiceServer server;
    private OpenMeteoClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new OpenMeteoClient(builder, GEO, FC);
    }

    private static String city(long id, String name, String code) {
        return """
                {"id":%d,"name":"%s","feature_code":"%s","admin2":"M","admin1":"E","country":"Brasil",
                 "latitude":-1.5,"longitude":2.5}""".formatted(id, name, code);
    }

    @Test
    void searchCities_filtersNonPopulatedPlacesAndMapsFields() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(GEO + "/v1/search")))
                .andExpect(method(HttpMethod.GET))
                .andExpect(queryParam("name", "S%C3%A3o%20Jos%C3%A9%2C%20SC"))
                .andExpect(queryParam("count", "10"))
                .andExpect(queryParam("language", "pt"))
                .andExpect(queryParam("format", "json"))
                .andRespond(withSuccess("{\"results\":[" + city(1, "Aeroporto", "AIRP") + ","
                        + city(2, "Cidade", "PPLA2") + "," + city(3, "Vila", "PPL") + "]}",
                        MediaType.APPLICATION_JSON));

        List<CityResponse> cities = client.searchCities("São José, SC");

        assertThat(cities).extracting(CityResponse::id).containsExactly(2L, 3L);
        assertThat(cities.get(0)).isEqualTo(new CityResponse(2, "Cidade", "M", "E", "Brasil", -1.5, 2.5));
        server.verify();
    }

    @Test
    void searchCities_limitsToFiveInApiOrder() {
        String results = String.join(",", java.util.stream.IntStream.rangeClosed(1, 8)
                .mapToObj(i -> city(i, "C" + i, "PPL")).toList());
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(GEO)))
                .andRespond(withSuccess("{\"results\":[" + results + "]}", MediaType.APPLICATION_JSON));

        assertThat(client.searchCities("Cidade")).extracting(CityResponse::id).containsExactly(1L, 2L, 3L, 4L, 5L);
    }

    @Test
    void searchCities_absentOrEmptyResults_returnsEmptyList() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(GEO)))
                .andRespond(withSuccess("{\"generationtime_ms\":0.1}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(GEO)))
                .andRespond(withSuccess("{\"results\":[" + city(1, "Aeroporto", "AIRP") + "]}", MediaType.APPLICATION_JSON));

        assertThat(client.searchCities("Xyzwq")).isEmpty();
        assertThat(client.searchCities("Aeroporto")).isEmpty();
    }

    @Test
    void searchCities_5xx_isUnavailable() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(GEO))).andRespond(withServerError());

        assertThatThrownBy(() -> client.searchCities("Curitiba")).isInstanceOf(UpstreamUnavailableException.class);
    }

    @Test
    void searchCities_invalidJson_isUnavailable() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(GEO)))
                .andRespond(withSuccess("<html>", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.searchCities("Curitiba")).isInstanceOf(UpstreamUnavailableException.class);
    }

    @Test
    void searchCities_timeouts_are504() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(GEO)))
                .andRespond(withException(new SocketTimeoutException("read")));
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(GEO)))
                .andRespond(withException(new HttpTimeoutException("req")));
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(GEO)))
                .andRespond(withException(new HttpConnectTimeoutException("connect")));

        for (int i = 0; i < 3; i++) {
            assertThatThrownBy(() -> client.searchCities("Curitiba")).isInstanceOf(UpstreamTimeoutException.class);
        }
    }

    @Test
    void searchCities_connectionFailure_isUnavailable() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(GEO)))
                .andRespond(withException(new java.net.ConnectException("refused")));

        assertThatThrownBy(() -> client.searchCities("Curitiba")).isInstanceOf(UpstreamUnavailableException.class);
    }

    private static final String CURRENT = """
            {"current":{"time":"2026-12-15T14:30","temperature_2m":23.4,"apparent_temperature":24.1,
            "relative_humidity_2m":65,"wind_speed_10m":11.9,"wind_direction_10m":50,"weather_code":61,"is_day":1}}""";

    @Test
    void currentWeather_success() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(FC + "/v1/forecast")))
                .andExpect(queryParam("latitude", "-27.61528"))
                .andExpect(queryParam("longitude", "-48.6275"))
                .andExpect(queryParam("timezone", "auto"))
                .andRespond(withSuccess(CURRENT, MediaType.APPLICATION_JSON));

        OpenMeteoClient.Current c = client.currentWeather(-27.61528, -48.6275);

        assertThat(c.time()).isEqualTo("2026-12-15T14:30");
        assertThat(c.temperature()).isEqualTo(23.4);
        assertThat(c.weatherCode()).isEqualTo(61);
        assertThat(c.isDay()).isEqualTo(1);
    }

    @Test
    void currentWeather_missingCurrent_isUnavailable() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(FC)))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.currentWeather(0, 0)).isInstanceOf(UpstreamUnavailableException.class);
    }

    @Test
    void currentWeather_5xxAndTimeout() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(FC))).andRespond(withServerError());
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(FC)))
                .andRespond(withException(new SocketTimeoutException("read")));

        assertThatThrownBy(() -> client.currentWeather(0, 0)).isInstanceOf(UpstreamUnavailableException.class);
        assertThatThrownBy(() -> client.currentWeather(0, 0)).isInstanceOf(UpstreamTimeoutException.class);
    }
}
