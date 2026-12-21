package com.cezar.dev.airquality.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.web.server.ResponseStatusException;

class WeatherServiceTest {

    private final OpenMeteoClient client = mock(OpenMeteoClient.class);
    private final WeatherService service = new WeatherService(client);

    private void upstream(int code, int isDay, double degrees) {
        when(client.currentWeather(anyDouble(), anyDouble())).thenReturn(new OpenMeteoClient.Current(
                "2026-12-15T14:30", 23.4, 24.1, 65, 11.9, degrees, code, isDay));
    }

    @Test
    void mapsAllFields() {
        upstream(61, 1, 50);

        assertThat(service.currentWeather("-27.6", "-48.6")).isEqualTo(new WeatherResponse(
                "2026-12-15T14:30", 23.4, 24.1, 65, 11.9, "NE", 61, "Chuva fraca", "rainy"));
    }

    @ParameterizedTest
    @CsvSource({"0,1,sunny", "0,0,bedtime", "1,1,partly_cloudy_day", "2,0,partly_cloudy_night",
            "3,0,cloud", "45,1,foggy", "57,1,weather_mix", "77,0,weather_snowy", "99,1,thunderstorm"})
    void iconDependsOnDayNight(int code, int isDay, String icon) {
        upstream(code, isDay, 0);

        assertThat(service.currentWeather("0", "0").icon()).isEqualTo(icon);
    }

    @Test
    void unknownCode() {
        upstream(1234, 1, 0);

        WeatherResponse r = service.currentWeather("0", "0");

        assertThat(r.description()).isEqualTo("Condição desconhecida");
        assertThat(r.icon()).isEqualTo("cloud");
    }

    @ParameterizedTest
    @CsvSource({"0,N", "22,N", "23,NE", "45,NE", "90,L", "135,SE", "180,S", "225,SO", "270,O", "315,NO",
            "337,NO", "338,N", "360,N"})
    void cardinal(double degrees, String expected) {
        assertThat(WeatherService.cardinal(degrees)).isEqualTo(expected);
    }

    @Test
    void invalidNameIs400WithoutCallingClient() {
        for (String name : new String[] {null, "", "  ", "a", " a ", "x".repeat(101)}) {
            assertThatThrownBy(() -> service.searchCities(name))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            e -> assertThat(e.getReason()).isEqualTo(WeatherService.CITIES_DETAIL));
        }
        verifyNoInteractions(client);
    }

    @Test
    void invalidCoordsAre400() {
        String[][] bad = {{null, "0"}, {"0", null}, {"abc", "0"}, {"91", "0"}, {"0", "181"}, {"NaN", "0"}, {"", "0"}};
        for (String[] b : bad) {
            assertThatThrownBy(() -> service.currentWeather(b[0], b[1]))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            e -> assertThat(e.getReason()).isEqualTo(WeatherService.COORDS_DETAIL));
        }
        verifyNoInteractions(client);
    }
}
