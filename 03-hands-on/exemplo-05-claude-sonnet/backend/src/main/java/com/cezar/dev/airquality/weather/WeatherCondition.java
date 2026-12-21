package com.cezar.dev.airquality.weather;

import java.util.Arrays;

/** Mapeamento WMO weather_code -> descrição pt-BR + ícone Material Symbol. */
public enum WeatherCondition {
    CLEAR(0, "Céu limpo", "sunny", "bedtime"),
    MAINLY_CLEAR(1, "Predominantemente limpo", "partly_cloudy_day", "partly_cloudy_night"),
    PARTLY_CLOUDY(2, "Parcialmente nublado", "partly_cloudy_day", "partly_cloudy_night"),
    OVERCAST(3, "Nublado", "cloud", "cloud"),
    FOG(45, "Nevoeiro", "foggy", "foggy"),
    RIME_FOG(48, "Nevoeiro com geada", "foggy", "foggy"),
    DRIZZLE_LIGHT(51, "Garoa fraca", "rainy", "rainy"),
    DRIZZLE_MODERATE(53, "Garoa moderada", "rainy", "rainy"),
    DRIZZLE_DENSE(55, "Garoa intensa", "rainy", "rainy"),
    FREEZING_DRIZZLE_LIGHT(56, "Garoa congelante fraca", "weather_mix", "weather_mix"),
    FREEZING_DRIZZLE_DENSE(57, "Garoa congelante intensa", "weather_mix", "weather_mix"),
    RAIN_LIGHT(61, "Chuva fraca", "rainy", "rainy"),
    RAIN_MODERATE(63, "Chuva moderada", "rainy", "rainy"),
    RAIN_HEAVY(65, "Chuva forte", "rainy", "rainy"),
    FREEZING_RAIN_LIGHT(66, "Chuva congelante fraca", "weather_mix", "weather_mix"),
    FREEZING_RAIN_HEAVY(67, "Chuva congelante forte", "weather_mix", "weather_mix"),
    SNOW_LIGHT(71, "Neve fraca", "weather_snowy", "weather_snowy"),
    SNOW_MODERATE(73, "Neve moderada", "weather_snowy", "weather_snowy"),
    SNOW_HEAVY(75, "Neve forte", "weather_snowy", "weather_snowy"),
    SNOW_GRAINS(77, "Grãos de neve", "weather_snowy", "weather_snowy"),
    SHOWERS_LIGHT(80, "Pancadas de chuva fracas", "rainy", "rainy"),
    SHOWERS_MODERATE(81, "Pancadas de chuva moderadas", "rainy", "rainy"),
    SHOWERS_VIOLENT(82, "Pancadas de chuva violentas", "rainy", "rainy"),
    SNOW_SHOWERS_LIGHT(85, "Pancadas de neve fracas", "weather_snowy", "weather_snowy"),
    SNOW_SHOWERS_HEAVY(86, "Pancadas de neve fortes", "weather_snowy", "weather_snowy"),
    THUNDERSTORM(95, "Trovoada", "thunderstorm", "thunderstorm"),
    THUNDERSTORM_HAIL_LIGHT(96, "Trovoada com granizo fraco", "thunderstorm", "thunderstorm"),
    THUNDERSTORM_HAIL_HEAVY(99, "Trovoada com granizo forte", "thunderstorm", "thunderstorm"),
    UNKNOWN(-1, "Condição desconhecida", "cloud", "cloud");

    private final int code;
    private final String description;
    private final String dayIcon;
    private final String nightIcon;

    WeatherCondition(int code, String description, String dayIcon, String nightIcon) {
        this.code = code;
        this.description = description;
        this.dayIcon = dayIcon;
        this.nightIcon = nightIcon;
    }

    public static WeatherCondition fromCode(int code) {
        return Arrays.stream(values()).filter(c -> c.code == code).findFirst().orElse(UNKNOWN);
    }

    public String description() {
        return description;
    }

    public String icon(boolean day) {
        return day ? dayIcon : nightIcon;
    }
}
