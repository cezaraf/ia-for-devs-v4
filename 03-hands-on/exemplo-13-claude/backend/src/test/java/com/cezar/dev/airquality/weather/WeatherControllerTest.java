package com.cezar.dev.airquality.weather;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;

@WebMvcTest
@Import(WeatherService.class)
@ExtendWith(OutputCaptureExtension.class)
class WeatherControllerTest {
    private static final String NAME_ERROR = "O parâmetro 'name' deve ter entre 2 e 100 caracteres.";
    private static final String COORDS_ERROR =
            "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.";
    private static final String PROBLEM = "application/problem+json";

    @Autowired MockMvc mvc;
    @MockitoBean OpenMeteoClient client;

    private static OpenMeteoClient.CurrentConditions rain() {
        return new OpenMeteoClient.CurrentConditions("2026-12-15T14:30", 20.4, 21, 80, 12.5, 45, 61, true);
    }

    @Test
    @DisplayName("SCN-012 busca de cidades pela API devolve array com os 7 campos")
    void cities() throws Exception {
        when(client.searchCities("São José")).thenReturn(List.of(
                new CityResponse(1, "São José", "São José", "Santa Catarina", "Brasil", -27.6, -48.6),
                new CityResponse(2, "São José", "Braço do Norte", "Santa Catarina", "Brasil", -28.2, -49.1)));
        mvc.perform(get("/api/cities").param("name", "São José"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].admin2").value("Braço do Norte"))
                .andExpect(jsonPath("$[1].admin1").value("Santa Catarina"))
                .andExpect(jsonPath("$[1].country").value("Brasil"))
                .andExpect(jsonPath("$[1].latitude").value(-28.2))
                .andExpect(jsonPath("$[1].longitude").value(-49.1));
    }

    @ParameterizedTest(name = "SCN-013 lat={0} lon={1}")
    @CsvSource({"-25.42778,-49.27306", "90,180", "-90,-180"})
    @DisplayName("SCN-013 clima atual pela API devolve os 9 campos")
    void weather(String lat, String lon) throws Exception {
        when(client.fetchCurrent(anyDouble(), anyDouble())).thenReturn(rain());
        mvc.perform(get("/api/weather").param("latitude", lat).param("longitude", lon))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(9))
                .andExpect(jsonPath("$.observedAt").value("2026-12-15T14:30"))
                .andExpect(jsonPath("$.temperature").value(20.4))
                .andExpect(jsonPath("$.relativeHumidity").value(80))
                .andExpect(jsonPath("$.windDirectionCardinal").value("NE"))
                .andExpect(jsonPath("$.weatherCode").value(61))
                .andExpect(jsonPath("$.description").value("Chuva fraca"))
                .andExpect(jsonPath("$.icon").value("rainy"));
    }

    @ParameterizedTest(name = "SCN-014 {0}")
    @ValueSource(strings = {"/api/cities?name=a", "/api/cities", "/api/cities?name=%20%20%20"})
    @DisplayName("SCN-014 nome inválido -> 400 problem+json sem consultar o provedor")
    void invalidName(String uri) throws Exception {
        mvc.perform(get(java.net.URI.create(uri))).andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(NAME_ERROR))
                .andExpect(jsonPath("$.instance").value(uri.substring(0, uri.indexOf('?') < 0 ? uri.length() : uri.indexOf('?'))));
        verifyNoInteractions(client);
    }

    @Test
    @DisplayName("SCN-014 nome com 101 caracteres -> 400")
    void nameTooLong() throws Exception {
        mvc.perform(get("/api/cities").param("name", "a".repeat(101))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(NAME_ERROR));
        verifyNoInteractions(client);
    }

    @Test
    @DisplayName("SCN-015 nome aparado antes da consulta ao provedor")
    void nameTrimmed() throws Exception {
        when(client.searchCities(anyString())).thenReturn(List.of());
        mvc.perform(get(java.net.URI.create("/api/cities?name=%20ab%20"))).andExpect(status().isOk());
        verify(client).searchCities("ab");
    }

    @ParameterizedTest(name = "SCN-016 {0}")
    @ValueSource(strings = {"latitude=91&longitude=0", "latitude=abc&longitude=0", "latitude=0",
        "latitude=0&longitude=-181", "latitude=NaN&longitude=0", "latitude=10d&longitude=0", "latitude=0&longitude=0x1p2"})
    @DisplayName("SCN-016 coordenadas inválidas -> 400 problem+json sem consultar o provedor")
    void invalidCoords(String query) throws Exception {
        mvc.perform(get("/api/weather?" + query)).andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.detail").value(COORDS_ERROR))
                .andExpect(jsonPath("$.instance").value("/api/weather"));
        verifyNoInteractions(client);
    }

    @Test
    @DisplayName("SCN-017 provedor indisponível -> 502 nos dois endpoints")
    void unavailable() throws Exception {
        when(client.searchCities(anyString())).thenThrow(new UpstreamUnavailableException());
        when(client.fetchCurrent(anyDouble(), anyDouble())).thenThrow(new UpstreamUnavailableException());
        for (String uri : List.of("/api/cities?name=Curitiba", "/api/weather?latitude=0&longitude=0"))
            mvc.perform(get(uri)).andExpect(status().isBadGateway())
                    .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                    .andExpect(jsonPath("$.detail").value("Serviço de clima indisponível."));
    }

    @Test
    @DisplayName("SCN-018 provedor sem resposta a tempo -> 504 nos dois endpoints")
    void timeout() throws Exception {
        when(client.searchCities(anyString())).thenThrow(new UpstreamTimeoutException());
        when(client.fetchCurrent(anyDouble(), anyDouble())).thenThrow(new UpstreamTimeoutException());
        for (String uri : List.of("/api/cities?name=Curitiba", "/api/weather?latitude=0&longitude=0"))
            mvc.perform(get(uri)).andExpect(status().isGatewayTimeout())
                    .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                    .andExpect(jsonPath("$.detail").value("O serviço de clima não respondeu a tempo."));
    }

    @Test
    @DisplayName("SCN-019 rota inexistente -> 404 problem+json com instance")
    void notFound() throws Exception {
        mvc.perform(get("/api/inexistente")).andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.instance").value("/api/inexistente"))
                .andExpect(jsonPath("$.detail").value("Recurso não encontrado."));
    }

    @Test
    @DisplayName("REVIEW-007 método não permitido -> 405 problem+json com detail fixo pt-BR")
    void methodNotAllowed() throws Exception {
        mvc.perform(post("/api/cities")).andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.detail").value("Método não permitido."));
    }

    @Test
    @DisplayName("REVIEW-006 coordenada gigante -> 400 rápido")
    void hugeCoordinate() throws Exception {
        String big = "9".repeat(16000) + "x";
        long t0 = System.nanoTime();
        mvc.perform(get("/api/weather?latitude=" + big + "&longitude=0")).andExpect(status().isBadRequest());
        org.assertj.core.api.Assertions.assertThat((System.nanoTime() - t0) / 1_000_000).isLessThan(500);
    }

    @Test
    @DisplayName("SCN-020 healthcheck continua respondendo OK")
    void healthcheck() throws Exception {
        mvc.perform(get("/healthcheck")).andExpect(status().isOk()).andExpect(content().string("OK"));
    }

    @ParameterizedTest(name = "SCN-051 {0}")
    @ValueSource(strings = {"200", "502", "504"})
    @DisplayName("SCN-051 coordenadas ausentes do log nas respostas 200/502/504")
    void noCoordinatesInLog(String code, CapturedOutput output) throws Exception {
        switch (code) {
            case "200" -> when(client.fetchCurrent(anyDouble(), anyDouble())).thenReturn(rain());
            case "502" -> when(client.fetchCurrent(anyDouble(), anyDouble())).thenThrow(new UpstreamUnavailableException());
            default -> when(client.fetchCurrent(anyDouble(), anyDouble())).thenThrow(new UpstreamTimeoutException());
        }
        mvc.perform(get("/api/weather?latitude=-27.6153&longitude=-48.6318"))
                .andExpect(status().is(Integer.parseInt(code)));
        assertThat(output.getAll()).doesNotContain("-27.6153").doesNotContain("-48.6318");
    }
}
