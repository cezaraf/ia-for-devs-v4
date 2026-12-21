package com.cezar.dev.airquality.weather;

import java.util.Arrays;

public enum WeatherCondition {
    CLEAR(0, "Céu limpo", "sunny", "bedtime"),
    MAINLY_CLEAR(1, "Predominantemente limpo", "partly_cloudy_day", "partly_cloudy_night"),
    PARTLY_CLOUDY(2, "Parcialmente nublado", "partly_cloudy_day", "partly_cloudy_night"),
    OVERCAST(3, "Nublado", "cloud"),
    FOG(45, "Nevoeiro", "foggy"),
    RIME_FOG(48, "Nevoeiro com geada", "foggy"),
    DRIZZLE_LIGHT(51, "Garoa fraca", "rainy"),
    DRIZZLE_MODERATE(53, "Garoa moderada", "rainy"),
    DRIZZLE_DENSE(55, "Garoa intensa", "rainy"),
    FREEZING_DRIZZLE_LIGHT(56, "Garoa congelante fraca", "weather_mix"),
    FREEZING_DRIZZLE_DENSE(57, "Garoa congelante intensa", "weather_mix"),
    RAIN_SLIGHT(61, "Chuva fraca", "rainy"),
    RAIN_MODERATE(63, "Chuva moderada", "rainy"),
    RAIN_HEAVY(65, "Chuva forte", "rainy"),
    FREEZING_RAIN_LIGHT(66, "Chuva congelante fraca", "weather_mix"),
    FREEZING_RAIN_HEAVY(67, "Chuva congelante forte", "weather_mix"),
    SNOW_SLIGHT(71, "Neve fraca", "weather_snowy"),
    SNOW_MODERATE(73, "Neve moderada", "weather_snowy"),
    SNOW_HEAVY(75, "Neve forte", "weather_snowy"),
    SNOW_GRAINS(77, "Grãos de neve", "weather_snowy"),
    SHOWERS_SLIGHT(80, "Pancadas de chuva fracas", "rainy"),
    SHOWERS_MODERATE(81, "Pancadas de chuva moderadas", "rainy"),
    SHOWERS_VIOLENT(82, "Pancadas de chuva violentas", "rainy"),
    SNOW_SHOWERS_SLIGHT(85, "Pancadas de neve fracas", "weather_snowy"),
    SNOW_SHOWERS_HEAVY(86, "Pancadas de neve fortes", "weather_snowy"),
    THUNDERSTORM(95, "Trovoada", "thunderstorm"),
    THUNDERSTORM_HAIL_SLIGHT(96, "Trovoada com granizo fraco", "thunderstorm"),
    THUNDERSTORM_HAIL_HEAVY(99, "Trovoada com granizo forte", "thunderstorm"),
    UNKNOWN(-1, "Condição desconhecida", "cloud");

    private final int code;
    private final String description;
    private final String dayIcon;
    private final String nightIcon;

    WeatherCondition(int code, String description, String icon) {
        this(code, description, icon, icon);
    }

    WeatherCondition(int code, String description, String dayIcon, String nightIcon) {
        this.code = code;
        this.description = description;
        this.dayIcon = dayIcon;
        this.nightIcon = nightIcon;
    }

    public static WeatherCondition fromCode(int code) {
        return Arrays.stream(values())
                .filter(c -> c != UNKNOWN && c.code == code)
                .findFirst()
                .orElse(UNKNOWN);
    }

    public String description() {
        return description;
    }

    public String icon(boolean day) {
        return day ? dayIcon : nightIcon;
    }
}
