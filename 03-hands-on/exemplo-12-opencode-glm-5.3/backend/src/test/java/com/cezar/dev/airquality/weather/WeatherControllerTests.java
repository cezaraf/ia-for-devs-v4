package com.cezar.dev.airquality.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.SocketTimeoutException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;

/**
 * Testa o {@link WeatherController} com MockMvc (setup standalone com o advice real): 200, 400s,
 * 502 e 504 em {@code application/problem+json} com o {@code detail} exato. Nenhum teste chama a
 * Open-Meteo real (o upstream é simulado com MockRestServiceServer).
 */
class WeatherControllerTests {

    private static final MediaType PROBLEM_JSON = MediaType.parseMediaType("application/problem+json");

    private MockMvc mockMvc;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        OpenMeteoClient client = new OpenMeteoClient(builder, "https://geocoding.test",
                "https://forecast.test");
        WeatherService service = new WeatherService(client);
        mockMvc = MockMvcBuilders.standaloneSetup(new WeatherController(service))
                .setControllerAdvice(new WeatherExceptionHandler())
                .build();
    }

    @Test
    void citiesReturns200WithCandidates() throws Exception {
        server.expect(requestTo("https://geocoding.test/v1/search?name=Curitiba&count=10"
                        + "&language=pt&format=json"))
                .andRespond(withSuccess(
                        """
                        {"results":[{"id":3448744,"name":"Curitiba","feature_code":"PPLA",\
                        "admin2":null,"admin1":"Paraná","country":"Brasil",\
                        "latitude":-25.43,"longitude":-49.27}]}""",
                        MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/cities").param("name", "Curitiba"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(3448744))
                .andExpect(jsonPath("$[0].name").value("Curitiba"))
                .andExpect(jsonPath("$[0].admin2").doesNotExist())
                .andExpect(jsonPath("$[0].admin1").value("Paraná"))
                .andExpect(jsonPath("$[0].country").value("Brasil"))
                .andExpect(jsonPath("$[0].latitude").value(-25.43))
                .andExpect(jsonPath("$[0].longitude").value(-49.27));

        server.verify();
    }

    @Test
    void citiesWithoutNameReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/cities"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(WeatherService.NAME_DETAIL));
    }

    @Test
    void citiesWithShortNameReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/cities").param("name", "a"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(WeatherService.NAME_DETAIL));
    }

    @Test
    void citiesWithTooLongNameReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/cities").param("name", "a".repeat(101)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(WeatherService.NAME_DETAIL));
    }

    @Test
    void citiesWithUpstreamFailureReturns502ProblemDetail() throws Exception {
        server.expect(requestTo("https://geocoding.test/v1/search?name=Curitiba&count=10"
                        + "&language=pt&format=json"))
                .andRespond(withServerError());

        String body = mockMvc.perform(get("/api/cities").param("name", "Curitiba"))
                .andExpect(status().isBadGateway())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Serviço de clima indisponível."))
                .andReturn().getResponse().getContentAsString();

        assertThat(body).contains("\"type\"").contains("\"title\"").contains("\"status\"")
                .contains("\"instance\"");
        server.verify();
    }

    @Test
    void citiesWithUpstreamTimeoutReturns504ProblemDetail() throws Exception {
        server.expect(requestTo("https://geocoding.test/v1/search?name=Curitiba&count=10"
                        + "&language=pt&format=json"))
                .andRespond(withException(new SocketTimeoutException("Read timed out")));

        mockMvc.perform(get("/api/cities").param("name", "Curitiba"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("O serviço de clima não respondeu a tempo."));
        server.verify();
    }

    @Test
    void weatherReturns200WithCurrentConditions() throws Exception {
        server.expect(requestTo("https://forecast.test/v1/forecast?latitude=-25.43"
                        + "&longitude=-49.27&current=temperature_2m,apparent_temperature,"
                        + "relative_humidity_2m,wind_speed_10m,wind_direction_10m,weather_code,"
                        + "is_day&timezone=auto"))
                .andRespond(withSuccess(
                        """
                        {"current":{"time":"2026-12-15T14:30","temperature_2m":23.4,\
                        "apparent_temperature":24.1,"relative_humidity_2m":65,"wind_speed_10m":11.9,\
                        "wind_direction_10m":50,"weather_code":61,"is_day":1}}""",
                        MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/weather").param("latitude", "-25.43").param("longitude", "-49.27"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.observedAt").value("2026-12-15T14:30"))
                .andExpect(jsonPath("$.temperature").value(23.4))
                .andExpect(jsonPath("$.apparentTemperature").value(24.1))
                .andExpect(jsonPath("$.relativeHumidity").value(65))
                .andExpect(jsonPath("$.windSpeed").value(11.9))
                .andExpect(jsonPath("$.windDirectionCardinal").value("NE"))
                .andExpect(jsonPath("$.weatherCode").value(61))
                .andExpect(jsonPath("$.description").value("Chuva fraca"))
                .andExpect(jsonPath("$.icon").value("rainy"));

        server.verify();
    }

    @Test
    void weatherWithLatitudeOutOfRangeReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/weather").param("latitude", "91").param("longitude", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(WeatherService.COORDINATES_DETAIL));
    }

    @Test
    void weatherWithNonNumericLatitudeReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/weather").param("latitude", "abc").param("longitude", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(WeatherService.COORDINATES_DETAIL));
    }

    @Test
    void weatherWithMissingLongitudeReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/weather").param("latitude", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(WeatherService.COORDINATES_DETAIL));
    }

    @Test
    void weatherWithUpstreamFailureReturns502ProblemDetail() throws Exception {
        server.expect(requestTo("https://forecast.test/v1/forecast?latitude=10.0"
                        + "&longitude=10.0&current=temperature_2m,apparent_temperature,"
                        + "relative_humidity_2m,wind_speed_10m,wind_direction_10m,weather_code,"
                        + "is_day&timezone=auto"))
                .andRespond(withServerError());

        mockMvc.perform(get("/api/weather").param("latitude", "10").param("longitude", "10"))
                .andExpect(status().isBadGateway())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Serviço de clima indisponível."));
        server.verify();
    }
}
