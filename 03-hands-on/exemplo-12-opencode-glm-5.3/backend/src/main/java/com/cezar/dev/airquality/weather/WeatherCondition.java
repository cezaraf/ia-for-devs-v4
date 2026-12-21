package com.cezar.dev.airquality.weather;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Mapeamento dos códigos WMO retornados pela Open-Meteo para descrição pt-BR e ícone
 * (Material Symbols), variando entre dia e noite.
 */
public enum WeatherCondition {

    CLEAR_SKY(0, "Céu limpo", "sunny", "bedtime"),
    MAINLY_CLEAR(1, "Predominantemente limpo", "partly_cloudy_day", "partly_cloudy_night"),
    PARTLY_CLOUDY(2, "Parcialmente nublado", "partly_cloudy_day", "partly_cloudy_night"),
    OVERCAST(3, "Nublado", "cloud", "cloud"),
    FOG(45, "Nevoeiro", "foggy", "foggy"),
    RIME_FOG(48, "Nevoeiro com geada", "foggy", "foggy"),
    LIGHT_DRIZZLE(51, "Garoa fraca", "rainy", "rainy"),
    MODERATE_DRIZZLE(53, "Garoa moderada", "rainy", "rainy"),
    DENSE_DRIZZLE(55, "Garoa intensa", "rainy", "rainy"),
    LIGHT_FREEZING_DRIZZLE(56, "Garoa congelante fraca", "weather_mix", "weather_mix"),
    DENSE_FREEZING_DRIZZLE(57, "Garoa congelante intensa", "weather_mix", "weather_mix"),
    LIGHT_RAIN(61, "Chuva fraca", "rainy", "rainy"),
    MODERATE_RAIN(63, "Chuva moderada", "rainy", "rainy"),
    HEAVY_RAIN(65, "Chuva forte", "rainy", "rainy"),
    LIGHT_FREEZING_RAIN(66, "Chuva congelante fraca", "weather_mix", "weather_mix"),
    HEAVY_FREEZING_RAIN(67, "Chuva congelante forte", "weather_mix", "weather_mix"),
    LIGHT_SNOWFALL(71, "Neve fraca", "weather_snowy", "weather_snowy"),
    MODERATE_SNOWFALL(73, "Neve moderada", "weather_snowy", "weather_snowy"),
    HEAVY_SNOWFALL(75, "Neve forte", "weather_snowy", "weather_snowy"),
    SNOW_GRAINS(77, "Grãos de neve", "weather_snowy", "weather_snowy"),
    LIGHT_RAIN_SHOWERS(80, "Pancadas de chuva fracas", "rainy", "rainy"),
    MODERATE_RAIN_SHOWERS(81, "Pancadas de chuva moderadas", "rainy", "rainy"),
    VIOLENT_RAIN_SHOWERS(82, "Pancadas de chuva violentas", "rainy", "rainy"),
    LIGHT_SNOW_SHOWERS(85, "Pancadas de neve fracas", "weather_snowy", "weather_snowy"),
    HEAVY_SNOW_SHOWERS(86, "Pancadas de neve fortes", "weather_snowy", "weather_snowy"),
    THUNDERSTORM(95, "Trovoada", "thunderstorm", "thunderstorm"),
    THUNDERSTORM_LIGHT_HAIL(96, "Trovoada com granizo fraco", "thunderstorm", "thunderstorm"),
    THUNDERSTORM_HEAVY_HAIL(99, "Trovoada com granizo forte", "thunderstorm", "thunderstorm"),
    UNKNOWN(null, "Condição desconhecida", "cloud", "cloud");

    private static final Map<Integer, WeatherCondition> BY_CODE = Arrays.stream(values())
            .filter(condition -> condition.code != null)
            .collect(Collectors.toMap(WeatherCondition::code, Function.identity()));

    private final Integer code;
    private final String description;
    private final String dayIcon;
    private final String nightIcon;

    WeatherCondition(Integer code, String description, String dayIcon, String nightIcon) {
        this.code = code;
        this.description = description;
        this.dayIcon = dayIcon;
        this.nightIcon = nightIcon;
    }

    private Integer code() {
        return code;
    }

    public static WeatherCondition fromCode(Integer code) {
        if (code == null) {
            return UNKNOWN;
        }
        return BY_CODE.getOrDefault(code, UNKNOWN);
    }

    public String description() {
        return description;
    }

    public String icon(boolean isDay) {
        return isDay ? dayIcon : nightIcon;
    }
}
