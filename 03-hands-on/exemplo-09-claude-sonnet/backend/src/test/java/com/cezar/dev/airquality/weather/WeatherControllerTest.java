package com.cezar.dev.airquality.weather;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(WeatherController.class)
@Import({WeatherService.class, WeatherExceptionHandler.class})
class WeatherControllerTest {

    private static final String CITIES_400 = "O parâmetro 'name' deve ter entre 2 e 100 caracteres.";
    private static final String COORDS_400 =
            "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    OpenMeteoClient client;

    private static void problem(ResultActions r, int status, String detail) throws Exception {
        r.andExpect(status().is(status))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.detail").value(detail))
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.type").exists())
                .andExpect(jsonPath("$.instance").exists());
    }

    @Test
    void cities200() throws Exception {
        when(client.searchCities("Curitiba")).thenReturn(
                List.of(new CityResponse(1, "Curitiba", "Curitiba", "Paraná", "Brasil", -25.4, -49.2)));

        mvc.perform(get("/api/cities").param("name", " Curitiba "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Curitiba"))
                .andExpect(jsonPath("$[0].admin1").value("Paraná"));
    }

    @Test
    void cities400() throws Exception {
        problem(mvc.perform(get("/api/cities").param("name", "a")), 400, CITIES_400);
        problem(mvc.perform(get("/api/cities")), 400, CITIES_400);
    }

    @Test
    void cities502And504() throws Exception {
        when(client.searchCities(anyString()))
                .thenThrow(new UpstreamUnavailableException("x"))
                .thenThrow(new UpstreamTimeoutException(new RuntimeException("secret")));

        problem(mvc.perform(get("/api/cities").param("name", "Curitiba")), 502, "Serviço de clima indisponível.");
        problem(mvc.perform(get("/api/cities").param("name", "Curitiba")), 504,
                "O serviço de clima não respondeu a tempo.");
    }

    @Test
    void weather200() throws Exception {
        when(client.currentWeather(anyDouble(), anyDouble())).thenReturn(new OpenMeteoClient.Current(
                "2026-12-15T14:30", 23.4, 24.1, 65, 11.9, 50.0, 61, 1));

        mvc.perform(get("/api/weather").param("latitude", "-27.6").param("longitude", "-48.6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.observedAt").value("2026-12-15T14:30"))
                .andExpect(jsonPath("$.windDirectionCardinal").value("NE"))
                .andExpect(jsonPath("$.description").value("Chuva fraca"))
                .andExpect(jsonPath("$.icon").value("rainy"));
    }

    @Test
    void weather400() throws Exception {
        problem(mvc.perform(get("/api/weather").param("latitude", "91").param("longitude", "0")), 400, COORDS_400);
        problem(mvc.perform(get("/api/weather").param("latitude", "abc").param("longitude", "0")), 400, COORDS_400);
        problem(mvc.perform(get("/api/weather").param("latitude", "0")), 400, COORDS_400);
    }

    @Test
    void weather502And504() throws Exception {
        when(client.currentWeather(anyDouble(), anyDouble()))
                .thenThrow(new UpstreamUnavailableException("x"))
                .thenThrow(new UpstreamTimeoutException(new RuntimeException("x")));

        problem(mvc.perform(get("/api/weather").param("latitude", "0").param("longitude", "0")), 502,
                "Serviço de clima indisponível.");
        problem(mvc.perform(get("/api/weather").param("latitude", "0").param("longitude", "0")), 504,
                "O serviço de clima não respondeu a tempo.");
    }
}
