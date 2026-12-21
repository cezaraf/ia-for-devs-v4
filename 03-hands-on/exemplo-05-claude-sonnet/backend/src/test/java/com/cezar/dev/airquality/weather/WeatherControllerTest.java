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

@WebMvcTest(WeatherController.class)
@Import({WeatherService.class, WeatherExceptionHandler.class})
class WeatherControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean OpenMeteoClient client;

    @Test
    void citiesOk() throws Exception {
        when(client.searchCities(anyString())).thenReturn(
                List.of(new CityResponse(1, "Curitiba", null, "Paraná", "Brasil", -25.4, -49.2)));
        mvc.perform(get("/api/cities").param("name", "Curitiba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Curitiba"))
                .andExpect(jsonPath("$[0].admin2").doesNotExist());
    }

    @Test
    void weatherOk() throws Exception {
        when(client.currentWeather(anyDouble(), anyDouble())).thenReturn(new OpenMeteoClient.Current(
                "2026-12-15T14:30", 23.4, 24.1, 65, 11.9, 45.0, 61, 1));
        mvc.perform(get("/api/weather").param("latitude", "-25.4").param("longitude", "-49.2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Chuva fraca"))
                .andExpect(jsonPath("$.icon").value("rainy"))
                .andExpect(jsonPath("$.windDirectionCardinal").value("NE"));
    }

    @Test
    void badRequests() throws Exception {
        String name = "O parâmetro 'name' deve ter entre 2 e 100 caracteres.";
        String coords = "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.";
        mvc.perform(get("/api/cities").param("name", "a")).andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(name));
        mvc.perform(get("/api/cities")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(name));
        mvc.perform(get("/api/weather").param("latitude", "91").param("longitude", "0"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(coords));
        mvc.perform(get("/api/weather").param("latitude", "abc").param("longitude", "0"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(coords));
    }

    @Test
    void upstreamErrors() throws Exception {
        when(client.searchCities(anyString())).thenThrow(new UpstreamUnavailableException(null));
        when(client.currentWeather(anyDouble(), anyDouble())).thenThrow(new UpstreamTimeoutException(null));
        mvc.perform(get("/api/cities").param("name", "Curitiba")).andExpect(status().isBadGateway())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Serviço de clima indisponível."));
        mvc.perform(get("/api/weather").param("latitude", "0").param("longitude", "0"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.detail").value("O serviço de clima não respondeu a tempo."));
    }
}
