package com.cezar.dev.airquality.weather;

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
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = WeatherController.class)
@org.springframework.context.annotation.Import(WeatherExceptionHandler.class)
class WeatherControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private WeatherService weatherService;

	@Test
	void cities_returns200() throws Exception {
		when(weatherService.searchCities("Curitiba"))
				.thenReturn(
						List.of(
								new CityResponse(
										1,
										"Curitiba",
										"Curitiba",
										"Paraná",
										"Brasil",
										-25.0,
										-49.0)));
		mockMvc
				.perform(get("/api/cities").param("name", "Curitiba"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Curitiba"));
	}

	@Test
	void cities_returns400ProblemDetail() throws Exception {
		when(weatherService.searchCities(anyString()))
				.thenThrow(new InvalidWeatherRequestException("O parâmetro 'name' deve ter entre 2 e 100 caracteres."));
		mockMvc
				.perform(get("/api/cities").param("name", "a"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("O parâmetro 'name' deve ter entre 2 e 100 caracteres."));
	}

	@Test
	void weather_returns502ProblemDetail() throws Exception {
		when(weatherService.getWeather("-25", "-49")).thenThrow(new UpstreamUnavailableException());
		mockMvc
				.perform(get("/api/weather").param("latitude", "-25").param("longitude", "-49"))
				.andExpect(status().isBadGateway())
				.andExpect(jsonPath("$.detail").value("Serviço de clima indisponível."));
	}

	@Test
	void weather_returns504ProblemDetail() throws Exception {
		when(weatherService.getWeather("-25", "-49")).thenThrow(new UpstreamTimeoutException());
		mockMvc
				.perform(get("/api/weather").param("latitude", "-25").param("longitude", "-49"))
				.andExpect(status().isGatewayTimeout())
				.andExpect(jsonPath("$.detail").value("O serviço de clima não respondeu a tempo."));
	}

	@Test
	void weather_returns400ForInvalidCoordinates() throws Exception {
		when(weatherService.getWeather("91", "0"))
				.thenThrow(
						new InvalidWeatherRequestException(
								"Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios."));
		mockMvc
				.perform(get("/api/weather").param("latitude", "91").param("longitude", "0"))
				.andExpect(status().isBadRequest())
				.andExpect(
						jsonPath("$.detail")
								.value("Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios."));
	}

	@Test
	void problemDetailContentType() throws Exception {
		when(weatherService.searchCities(anyString()))
				.thenThrow(new InvalidWeatherRequestException("O parâmetro 'name' deve ter entre 2 e 100 caracteres."));
		mockMvc
				.perform(get("/api/cities").param("name", "a"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}
}