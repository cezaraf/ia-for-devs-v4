package com.cezar.dev.airquality.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class OpenMeteoClientTest {

	private MockRestServiceServer server;
	private OpenMeteoClient openMeteoClient;

	@BeforeEach
	void setUp() {
		RestClient.Builder builder = RestClient.builder();
		server = MockRestServiceServer.bindTo(builder).build();
		openMeteoClient = new OpenMeteoClient(builder, "http://geocoding.test", "http://forecast.test");
	}

	@Test
	void searchCities_filtersPopulatedPlacesAndLimitsToFive() {
		String body =
				"""
				{
				  "results": [
				    {"id": 1, "name": "A", "feature_code": "AIRP", "latitude": 0, "longitude": 0},
				    {"id": 2, "name": "B", "feature_code": "PPLC", "latitude": 1, "longitude": 1},
				    {"id": 3, "name": "C", "feature_code": "PPL", "latitude": 2, "longitude": 2},
				    {"id": 4, "name": "D", "feature_code": "PPLA", "latitude": 3, "longitude": 3},
				    {"id": 5, "name": "E", "feature_code": "PPLX", "latitude": 4, "longitude": 4},
				    {"id": 6, "name": "F", "feature_code": "PPL", "latitude": 5, "longitude": 5},
				    {"id": 7, "name": "G", "feature_code": "PPL", "latitude": 6, "longitude": 6}
				  ]
				}
				""";
		server.expect(requestTo(Matchers.containsString("/v1/search?name=Curitiba")))
				.andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

		List<CityResponse> cities = openMeteoClient.searchCities("Curitiba");

		assertThat(cities).hasSize(5);
		assertThat(cities.getFirst().name()).isEqualTo("B");
		server.verify();
	}

	@Test
	void searchCities_returnsEmptyWhenResultsMissing() {
		server.expect(requestTo(Matchers.containsString("/v1/search")))
				.andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
		assertThat(openMeteoClient.searchCities("Xyz")).isEmpty();
		server.verify();
	}

	@Test
	void searchCities_upstreamServerErrorMapsTo502() {
		server.expect(requestTo(Matchers.containsString("/v1/search")))
				.andRespond(withServerError());
		assertThatThrownBy(() -> openMeteoClient.searchCities("Erro"))
				.isInstanceOf(UpstreamUnavailableException.class);
		server.verify();
	}

	@Test
	void searchCities_invalidJsonMapsTo502() {
		server.expect(requestTo(Matchers.containsString("/v1/search")))
				.andRespond(withSuccess("not-json", MediaType.APPLICATION_JSON));
		assertThatThrownBy(() -> openMeteoClient.searchCities("Bad"))
				.isInstanceOf(UpstreamUnavailableException.class);
		server.verify();
	}

	@Test
	void fetchCurrentWeather_parsesCurrentObject() {
		String body =
				"""
				{
				  "current": {
				    "time": "2026-12-15T14:30",
				    "temperature_2m": 23.4,
				    "apparent_temperature": 24.1,
				    "relative_humidity_2m": 65,
				    "wind_speed_10m": 11.9,
				    "wind_direction_10m": 45,
				    "weather_code": 61,
				    "is_day": 1
				  }
				}
				""";
		server.expect(requestTo(Matchers.containsString("/v1/forecast")))
				.andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

		OpenMeteoClient.OpenMeteoCurrent current = openMeteoClient.fetchCurrentWeather(-25.0, -49.0);

		assertThat(current.time()).isEqualTo("2026-12-15T14:30");
		assertThat(current.weatherCode()).isEqualTo(61);
		server.verify();
	}

	@Test
	void fetchCurrentWeather_missingCurrentMapsTo502() {
		server.expect(requestTo(Matchers.containsString("/v1/forecast")))
				.andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
		assertThatThrownBy(() -> openMeteoClient.fetchCurrentWeather(0, 0))
				.isInstanceOf(UpstreamUnavailableException.class);
		server.verify();
	}

	@Test
	void fetchCurrentWeather_badRequestMapsTo502() {
		server.expect(requestTo(Matchers.containsString("/v1/forecast"))).andRespond(withBadRequest());
		assertThatThrownBy(() -> openMeteoClient.fetchCurrentWeather(1, 1))
				.isInstanceOf(UpstreamUnavailableException.class);
		server.verify();
	}
}