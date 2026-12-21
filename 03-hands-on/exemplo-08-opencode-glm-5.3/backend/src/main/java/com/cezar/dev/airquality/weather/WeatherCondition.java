package com.cezar.dev.airquality.weather;

/**
 * Mapeamento dos códigos WMO para descrição em pt-BR e ícone (Material Symbol),
 * podendo diferenciar ícone de dia e de noite.
 */
public enum WeatherCondition {

    CLEAR(0, "Céu limpo", "sunny", "bedtime"),
    PREDOMINANTLY_CLEAR(1, "Predominantemente limpo", "partly_cloudy_day", "partly_cloudy_night"),
    PARTLY_CLOUDY(2, "Parcialmente nublado", "partly_cloudy_day", "partly_cloudy_night"),
    OVERCAST(3, "Nublado", "cloud", "cloud"),
    FOG(45, "Nevoeiro", "foggy", "foggy"),
    FOG_WITH_RIME(48, "Nevoeiro com geada", "foggy", "foggy"),
    LIGHT_DRIZZLE(51, "Garoa fraca", "rainy", "rainy"),
    MODERATE_DRIZZLE(53, "Garoa moderada", "rainy", "rainy"),
    DENSE_DRIZZLE(55, "Garoa intensa", "rainy", "rainy"),
    LIGHT_FREEZING_DRIZZLE(56, "Garoa congelante fraca", "weather_mix", "weather_mix"),
    DENSE_FREEZING_DRIZZLE(57, "Garoa congelante intensa", "weather_mix", "weather_mix"),
    SLIGHT_RAIN(61, "Chuva fraca", "rainy", "rainy"),
    MODERATE_RAIN(63, "Chuva moderada", "rainy", "rainy"),
    HEAVY_RAIN(65, "Chuva forte", "rainy", "rainy"),
    LIGHT_FREEZING_RAIN(66, "Chuva congelante fraca", "weather_mix", "weather_mix"),
    HEAVY_FREEZING_RAIN(67, "Chuva congelante forte", "weather_mix", "weather_mix"),
    SLIGHT_SNOW(71, "Neve fraca", "weather_snowy", "weather_snowy"),
    MODERATE_SNOW(73, "Neve moderada", "weather_snowy", "weather_snowy"),
    HEAVY_SNOW(75, "Neve forte", "weather_snowy", "weather_snowy"),
    SNOW_GRAINS(77, "Grãos de neve", "weather_snowy", "weather_snowy"),
    SLIGHT_RAIN_SHOWERS(80, "Pancadas de chuva fracas", "rainy", "rainy"),
    MODERATE_RAIN_SHOWERS(81, "Pancadas de chuva moderadas", "rainy", "rainy"),
    VIOLENT_RAIN_SHOWERS(82, "Pancadas de chuva violentas", "rainy", "rainy"),
    SLIGHT_SNOW_SHOWERS(85, "Pancadas de neve fracas", "weather_snowy", "weather_snowy"),
    HEAVY_SNOW_SHOWERS(86, "Pancadas de neve fortes", "weather_snowy", "weather_snowy"),
    THUNDERSTORM(95, "Trovoada", "thunderstorm", "thunderstorm"),
    THUNDERSTORM_WITH_SLIGHT_HAIL(96, "Trovoada com granizo fraco", "thunderstorm", "thunderstorm"),
    THUNDERSTORM_WITH_HEAVY_HAIL(99, "Trovoada com granizo forte", "thunderstorm", "thunderstorm"),
    UNKNOWN(null, "Condição desconhecida", "cloud", "cloud");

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

    public static WeatherCondition fromCode(Integer code) {
        for (WeatherCondition condition : values()) {
            if (condition.code != null && condition.code.equals(code)) {
                return condition;
            }
        }
        return UNKNOWN;
    }

    public String description() {
        return description;
    }

    public String icon(boolean isDay) {
        return isDay ? dayIcon : nightIcon;
    }
}
