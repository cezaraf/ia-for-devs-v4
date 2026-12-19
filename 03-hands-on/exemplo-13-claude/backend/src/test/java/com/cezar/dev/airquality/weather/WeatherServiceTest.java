package com.cezar.dev.airquality.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class WeatherServiceTest {

    private static OpenMeteoClient.CurrentConditions at(int code, boolean day) {
        return new OpenMeteoClient.CurrentConditions("2026-12-15T14:30", 1, 1, 1, 1, 0, code, day);
    }

    static Stream<Arguments> wmo() {
        String[][] t = {
            {"0", "Céu limpo", "sunny", "bedtime"},
            {"1", "Predominantemente limpo", "partly_cloudy_day", "partly_cloudy_night"},
            {"2", "Parcialmente nublado", "partly_cloudy_day", "partly_cloudy_night"},
            {"3", "Nublado", "cloud", "cloud"},
            {"45", "Nevoeiro", "foggy", "foggy"},
            {"48", "Nevoeiro com geada", "foggy", "foggy"},
            {"51", "Garoa fraca", "rainy", "rainy"},
            {"53", "Garoa moderada", "rainy", "rainy"},
            {"55", "Garoa intensa", "rainy", "rainy"},
            {"56", "Garoa congelante fraca", "weather_mix", "weather_mix"},
            {"57", "Garoa congelante intensa", "weather_mix", "weather_mix"},
            {"61", "Chuva fraca", "rainy", "rainy"},
            {"63", "Chuva moderada", "rainy", "rainy"},
            {"65", "Chuva forte", "rainy", "rainy"},
            {"66", "Chuva congelante fraca", "weather_mix", "weather_mix"},
            {"67", "Chuva congelante forte", "weather_mix", "weather_mix"},
            {"71", "Neve fraca", "weather_snowy", "weather_snowy"},
            {"73", "Neve moderada", "weather_snowy", "weather_snowy"},
            {"75", "Neve forte", "weather_snowy", "weather_snowy"},
            {"77", "Grãos de neve", "weather_snowy", "weather_snowy"},
            {"80", "Pancadas de chuva fracas", "rainy", "rainy"},
            {"81", "Pancadas de chuva moderadas", "rainy", "rainy"},
            {"82", "Pancadas de chuva violentas", "rainy", "rainy"},
            {"85", "Pancadas de neve fracas", "weather_snowy", "weather_snowy"},
            {"86", "Pancadas de neve fortes", "weather_snowy", "weather_snowy"},
            {"95", "Trovoada", "thunderstorm", "thunderstorm"},
            {"96", "Trovoada com granizo fraco", "thunderstorm", "thunderstorm"},
            {"99", "Trovoada com granizo forte", "thunderstorm", "thunderstorm"},
        };
        return Stream.of(t).flatMap(r -> Stream.of(
                Arguments.of(Integer.parseInt(r[0]), true, r[1], r[2]),
                Arguments.of(Integer.parseInt(r[0]), false, r[1], r[3])));
    }

    @ParameterizedTest(name = "SCN-008 código {0} dia={1}")
    @DisplayName("SCN-008 código WMO conhecido")
    @MethodSource("wmo")
    void knownCode(int code, boolean day, String description, String icon) {
        WeatherResponse r = WeatherService.toResponse(at(code, day));
        assertThat(r.description()).isEqualTo(description);
        assertThat(r.icon()).isEqualTo(icon);
    }

    @Test
    @DisplayName("SCN-009 código fora da tabela")
    void unknownCode() {
        WeatherResponse r = WeatherService.toResponse(at(42, true));
        assertThat(r.description()).isEqualTo("Condição desconhecida");
        assertThat(r.icon()).isEqualTo("cloud");
        assertThat(WeatherService.toResponse(at(-1, false)).description()).isEqualTo("Condição desconhecida");
    }

    @Test
    @DisplayName("BUG-003 direção do vento fora de 0..360 do provedor -> UpstreamUnavailableException (502)")
    void invalidWindDirection() {
        for (double d : new double[] {-50, 361, Double.NaN})
            assertThatThrownBy(() -> WeatherService.toResponse(
                    new OpenMeteoClient.CurrentConditions("2026-12-15T14:30", 1, 1, 1, 1, d, 0, true)))
                    .isInstanceOf(UpstreamUnavailableException.class);
    }

    @ParameterizedTest(name = "SCN-010 {0} graus -> {1}")
    @DisplayName("SCN-010 direção do vento em ponto cardeal")
    @MethodSource("cardinals")
    void cardinal(double degrees, String point) {
        assertThat(WeatherService.toCardinal(degrees)).isEqualTo(point);
    }

    static Stream<Arguments> cardinals() {
        return Stream.of(Arguments.of(0.0, "N"), Arguments.of(22.4, "N"), Arguments.of(22.5, "NE"),
                Arguments.of(90.0, "L"), Arguments.of(135.0, "SE"), Arguments.of(180.0, "S"),
                Arguments.of(225.0, "SO"), Arguments.of(270.0, "O"), Arguments.of(315.0, "NO"),
                Arguments.of(337.5, "N"), Arguments.of(360.0, "N"));
    }

    @Test
    @DisplayName("SCN-011 condições atuais mapeadas para a resposta")
    void fullMapping() {
        var c = new OpenMeteoClient.CurrentConditions("2026-12-15T14:30", 23.4, 24.1, 65, 11.9, 45, 61, true);
        assertThat(WeatherService.toResponse(c)).isEqualTo(new WeatherResponse(
                "2026-12-15T14:30", 23.4, 24.1, 65, 11.9, "NE", 61, "Chuva fraca", "rainy"));
    }

    private static final String NAME_ERROR = "O parâmetro 'name' deve ter entre 2 e 100 caracteres.";
    private static final String COORDS_ERROR =
            "Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.";

    @org.junit.jupiter.params.ParameterizedTest(name = "SCN-014 name=[{0}]")
    @org.junit.jupiter.params.provider.NullSource
    @org.junit.jupiter.params.provider.ValueSource(strings = {"", "a", "   ", " a "})
    @DisplayName("SCN-014 nome inválido -> 400 sem consultar o provedor")
    void invalidName(String name) {
        OpenMeteoClient client = org.mockito.Mockito.mock(OpenMeteoClient.class);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new WeatherService(client).searchCities(name))
                .isInstanceOfSatisfying(org.springframework.web.server.ResponseStatusException.class, e -> {
                    assertThat(e.getStatusCode().value()).isEqualTo(400);
                    assertThat(e.getReason()).isEqualTo(NAME_ERROR);
                });
        org.mockito.Mockito.verifyNoInteractions(client);
    }

    @Test
    @DisplayName("SCN-014 nome com 101 caracteres -> 400; 100 caracteres é aceito (SCN-015 aparado)")
    void nameLimits() {
        OpenMeteoClient client = org.mockito.Mockito.mock(OpenMeteoClient.class);
        WeatherService service = new WeatherService(client);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.searchCities("a".repeat(101)))
                .hasMessageContaining(NAME_ERROR);
        service.searchCities(" " + "a".repeat(100) + " ");
        org.mockito.Mockito.verify(client).searchCities("a".repeat(100));
    }

    @org.junit.jupiter.params.ParameterizedTest(name = "SCN-016 lat={0} lon={1}")
    @org.junit.jupiter.params.provider.CsvSource(nullValues = "null", value = {
        "91,0", "-91,0", "abc,0", "0,abc", "null,0", "0,null", "0,181", "0,-181", "NaN,0", "0,NaN", "Infinity,0", "'',0"})
    @DisplayName("SCN-016 coordenadas inválidas -> 400 sem consultar o provedor")
    void invalidCoords(String lat, String lon) {
        OpenMeteoClient client = org.mockito.Mockito.mock(OpenMeteoClient.class);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new WeatherService(client).getWeather(lat, lon))
                .isInstanceOfSatisfying(org.springframework.web.server.ResponseStatusException.class, e -> {
                    assertThat(e.getStatusCode().value()).isEqualTo(400);
                    assertThat(e.getReason()).isEqualTo(COORDS_ERROR);
                });
        org.mockito.Mockito.verifyNoInteractions(client);
    }
}
