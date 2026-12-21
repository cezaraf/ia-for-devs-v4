package com.cezar.dev.airquality.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WeatherServiceTest {

	@Mock
	private OpenMeteoClient openMeteoClient;

	@InjectMocks
	private WeatherService weatherService;

	@Test
	void getWeather_mapsConditionWindAndUnknownCode() {
		when(openMeteoClient.fetchCurrentWeather(anyDouble(), anyDouble()))
				.thenReturn(
						new OpenMeteoClient.OpenMeteoCurrent(
								"2026-12-15T14:30", 23.4, 24.1, 65, 11.9, 45, 61, 1))
				.thenReturn(
						new OpenMeteoClient.OpenMeteoCurrent(
								"2026-12-15T02:00", 1, 1, 1, 1, 315, 999, 0));

		WeatherResponse rainy = weatherService.getWeather("-25", "-49");
		assertThat(rainy.description()).isEqualTo("Chuva fraca");
		assertThat(rainy.icon()).isEqualTo("rainy");
		assertThat(rainy.windDirectionCardinal()).isEqualTo("NE");

		WeatherResponse unknown = weatherService.getWeather("-25", "-49");
		assertThat(unknown.description()).isEqualTo("Condição desconhecida");
		assertThat(unknown.icon()).isEqualTo("cloud");
		assertThat(unknown.windDirectionCardinal()).isEqualTo("NO");
	}

	@Test
	void getWeather_rejectsInvalidCoordinates() {
		assertThatThrownBy(() -> weatherService.getWeather("91", "0"))
				.isInstanceOf(InvalidWeatherRequestException.class);
		assertThatThrownBy(() -> weatherService.getWeather("abc", "0"))
				.isInstanceOf(InvalidWeatherRequestException.class);
	}

	@Test
	void searchCities_rejectsShortName() {
		assertThatThrownBy(() -> weatherService.searchCities("a"))
				.isInstanceOf(InvalidWeatherRequestException.class);
		when(openMeteoClient.searchCities(eq("ab"))).thenReturn(java.util.List.of());
		assertThat(weatherService.searchCities(" ab ")).isEmpty();
	}

	@Test
	void windDirectionCardinal_roundsToEightPoints() {
		assertThat(WeatherCondition.windDirectionCardinal(0)).isEqualTo("N");
		assertThat(WeatherCondition.windDirectionCardinal(90)).isEqualTo("L");
	}
}