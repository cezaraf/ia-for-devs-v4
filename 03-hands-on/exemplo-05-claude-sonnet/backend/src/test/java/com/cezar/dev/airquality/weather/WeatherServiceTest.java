package com.cezar.dev.airquality.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.stream.IntStream;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class WeatherServiceTest {

    MockRestServiceServer server;
    WeatherService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        service = new WeatherService(new OpenMeteoClient(builder, "http://geo", "http://fc"));
    }

    private static String geo(String code, int id) {
        return "{\"id\":%d,\"name\":\"C%d\",\"feature_code\":\"%s\",\"admin1\":\"SC\",\"country\":\"Brasil\","
                .formatted(id, id, code) + "\"latitude\":-27.6,\"longitude\":-48.6}";
    }

    private void geoResponse(String json) {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith("http://geo/v1/search")))
                .andExpect(queryParam("name", "S%C3%A3o%20Jos%C3%A9"))
                .andExpect(queryParam("language", "pt"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    }

    private static String forecast(int code, int isDay, double dir) {
        return ("{\"current\":{\"time\":\"2026-12-15T14:30\",\"temperature_2m\":23.4,"
                + "\"apparent_temperature\":24.1,\"relative_humidity_2m\":65,\"wind_speed_10m\":11.9,"
                + "\"wind_direction_10m\":%s,\"weather_code\":%d,\"is_day\":%d}}").formatted(dir, code, isDay);
    }

    private void forecastResponse(String json) {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith("http://fc/v1/forecast")))
                .andExpect(queryParam("timezone", "auto"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    }

    @Test
    void filtersNonPopulatedPlaces() {
        geoResponse("{\"results\":[" + geo("AIRP", 1) + "," + geo("PPLA", 2) + "]}");
        assertThat(service.searchCities("  São José ")).extracting(CityResponse::id).containsExactly(2L);
    }

    @Test
    void limitsToFive() {
        String items = IntStream.range(0, 8).mapToObj(i -> geo("PPL", i)).collect(Collectors.joining(","));
        geoResponse("{\"results\":[" + items + "]}");
        assertThat(service.searchCities("São José")).hasSize(5);
    }

    @Test
    void missingResultsIsEmpty() {
        geoResponse("{\"generationtime_ms\":0.5}");
        assertThat(service.searchCities("São José")).isEmpty();
    }

    @Test
    void serverErrorIs502() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith("http://geo"))).andRespond(withServerError());
        assertThatThrownBy(() -> service.searchCities("São José")).isInstanceOf(UpstreamUnavailableException.class);
    }

    @Test
    void invalidJsonIs502() {
        geoResponse("not json");
        assertThatThrownBy(() -> service.searchCities("São José")).isInstanceOf(UpstreamUnavailableException.class);
    }

    @Test
    void forecastWithoutCurrentIs502() {
        forecastResponse("{}");
        assertThatThrownBy(() -> service.currentWeather("1", "2")).isInstanceOf(UpstreamUnavailableException.class);
    }

    @Test
    void socketTimeoutIs504() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith("http://geo")))
                .andRespond(withException(new SocketTimeoutException("read")));
        assertThatThrownBy(() -> service.searchCities("São José")).isInstanceOf(UpstreamTimeoutException.class);
    }

    @Test
    void jdkHttpTimeoutsAre504() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith("http://fc")))
                .andRespond(withException(new HttpTimeoutException("read")));
        assertThatThrownBy(() -> service.currentWeather("1", "2")).isInstanceOf(UpstreamTimeoutException.class);
        server.reset();
        server.expect(requestTo(org.hamcrest.Matchers.startsWith("http://fc")))
                .andRespond(withException(new HttpConnectTimeoutException("connect")));
        assertThatThrownBy(() -> service.currentWeather("1", "2")).isInstanceOf(UpstreamTimeoutException.class);
    }

    @Test
    void connectionFailureIs502() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith("http://fc")))
                .andRespond(withException(new java.net.ConnectException("refused")));
        assertThatThrownBy(() -> service.currentWeather("1", "2")).isInstanceOf(UpstreamUnavailableException.class);
    }

    @Test
    void mapsDayAndNight() {
        forecastResponse(forecast(0, 1, 45));
        WeatherResponse day = service.currentWeather("-27.6", "-48.6");
        assertThat(day.icon()).isEqualTo("sunny");
        assertThat(day.description()).isEqualTo("Céu limpo");
        assertThat(day.windDirectionCardinal()).isEqualTo("NE");
        assertThat(day.observedAt()).isEqualTo("2026-12-15T14:30");
        server.reset();
        forecastResponse(forecast(0, 0, 45));
        assertThat(service.currentWeather("-27.6", "-48.6").icon()).isEqualTo("bedtime");
    }

    @Test
    void unknownCode() {
        forecastResponse(forecast(1234, 1, 0));
        WeatherResponse w = service.currentWeather("0", "0");
        assertThat(w.description()).isEqualTo("Condição desconhecida");
        assertThat(w.icon()).isEqualTo("cloud");
    }

    @Test
    void cardinals() {
        assertThat(WeatherService.cardinal(0)).isEqualTo("N");
        assertThat(WeatherService.cardinal(90)).isEqualTo("L");
        assertThat(WeatherService.cardinal(180)).isEqualTo("S");
        assertThat(WeatherService.cardinal(270)).isEqualTo("O");
        assertThat(WeatherService.cardinal(315)).isEqualTo("NO");
        assertThat(WeatherService.cardinal(359)).isEqualTo("N");
        assertThat(WeatherService.cardinal(22.4)).isEqualTo("N");
        assertThat(WeatherService.cardinal(22.5)).isEqualTo("NE");
        assertThat(WeatherService.cardinal(225)).isEqualTo("SO");
        assertThat(WeatherService.cardinal(135)).isEqualTo("SE");
    }

    @Test
    void validation() {
        assertThatThrownBy(() -> service.searchCities(" a ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.searchCities(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.searchCities("x".repeat(101))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.currentWeather("91", "0")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.currentWeather("abc", "0")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.currentWeather("0", null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.currentWeather("0", "181")).isInstanceOf(IllegalArgumentException.class);
    }
}
