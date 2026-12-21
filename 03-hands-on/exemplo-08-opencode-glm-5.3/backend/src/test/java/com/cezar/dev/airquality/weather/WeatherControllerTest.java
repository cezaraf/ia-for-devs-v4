package com.cezar.dev.airquality.weather;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cezar.dev.airquality.controllers.HealthCheckController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@WebMvcTest(controllers = { WeatherController.class, HealthCheckController.class })
class WeatherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeatherService weatherService;

    @Test
    void citiesReturns200WithJsonArray() throws Exception {
        when(weatherService.searchCities("Curitiba")).thenReturn(List.of(
                new CityResponse(3461784, "Curitiba", "Curitiba", "Paraná", "Brasil", -25.43, -49.27),
                new CityResponse(3461785, "Curitiba", "Curitiba", "Paraíba", "Brasil", -7.5, -36.5)));

        mockMvc.perform(get("/api/cities").param("name", "Curitiba"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].name").value("Curitiba"))
                .andExpect(jsonPath("$[0].admin1").value("Paraná"))
                .andExpect(jsonPath("$[1].admin1").value("Paraíba"));
    }

    @Test
    void weatherReturns200WithJsonContract() throws Exception {
        when(weatherService.currentWeather("-25.43", "-49.27")).thenReturn(
                new WeatherResponse("2026-12-15T14:30", 23.4, 24.1, 65, 11.9, "NE", 61,
                        "Chuva fraca", "rainy"));

        mockMvc.perform(get("/api/weather").param("latitude", "-25.43").param("longitude", "-49.27"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.observedAt").value("2026-12-15T14:30"))
                .andExpect(jsonPath("$.temperature").value(23.4))
                .andExpect(jsonPath("$.windDirectionCardinal").value("NE"))
                .andExpect(jsonPath("$.description").value("Chuva fraca"))
                .andExpect(jsonPath("$.icon").value("rainy"));
    }

    @Test
    void invalidNameReturns400ProblemDetail() throws Exception {
        when(weatherService.searchCities("a"))
                .thenThrow(new IllegalArgumentException(WeatherService.NAME_INVALID_DETAIL));

        assertProblem(400, "O parâmetro 'name' deve ter entre 2 e 100 caracteres.",
                get("/api/cities").param("name", "a"));
    }

    @Test
    void missingNameReturns400ProblemDetail() throws Exception {
        when(weatherService.searchCities(null))
                .thenThrow(new IllegalArgumentException(WeatherService.NAME_INVALID_DETAIL));

        assertProblem(400, "O parâmetro 'name' deve ter entre 2 e 100 caracteres.", get("/api/cities"));
    }

    @Test
    void invalidCoordinatesReturn400ProblemDetail() throws Exception {
        when(weatherService.currentWeather(any(), any()))
                .thenThrow(new IllegalArgumentException(WeatherService.COORDINATES_INVALID_DETAIL));

        assertProblem(400, "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.",
                get("/api/weather").param("latitude", "91").param("longitude", "0"));
        assertProblem(400, "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.",
                get("/api/weather").param("latitude", "abc").param("longitude", "0"));
    }

    @Test
    void upstreamUnavailableReturns502ProblemDetail() throws Exception {
        when(weatherService.searchCities("Curitiba")).thenThrow(new UpstreamUnavailableException());

        assertProblem(502, "Serviço de clima indisponível.",
                get("/api/cities").param("name", "Curitiba"));
    }

    @Test
    void upstreamTimeoutReturns504ProblemDetail() throws Exception {
        when(weatherService.currentWeather("10", "20")).thenThrow(new UpstreamTimeoutException());

        assertProblem(504, "O serviço de clima não respondeu a tempo.",
                get("/api/weather").param("latitude", "10").param("longitude", "20"));
    }

    @Test
    void healthcheckKeepsWorking() throws Exception {
        mockMvc.perform(get("/healthcheck"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }

    private void assertProblem(int status, String detail, MockHttpServletRequestBuilder request)
            throws Exception {
        mockMvc.perform(request)
                .andExpect(status().is(status))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.detail").value(detail));
    }
}
