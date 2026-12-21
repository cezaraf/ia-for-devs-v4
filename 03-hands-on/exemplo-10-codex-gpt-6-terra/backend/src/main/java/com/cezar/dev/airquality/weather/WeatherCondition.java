package com.cezar.dev.airquality.weather;

import java.util.Arrays;
public enum WeatherCondition {
  CODE_0(0, "Céu limpo", "sunny", "bedtime"),
  CODE_1(1, "Predominantemente limpo", "partly_cloudy_day", "partly_cloudy_night"),
  CODE_2(2, "Parcialmente nublado", "partly_cloudy_day", "partly_cloudy_night"),
  CODE_3(3, "Nublado", "cloud", "cloud"),
  CODE_45(45, "Nevoeiro", "foggy", "foggy"),
  CODE_48(48, "Nevoeiro com geada", "foggy", "foggy"),
  CODE_51(51, "Garoa fraca", "rainy", "rainy"),
  CODE_53(53, "Garoa moderada", "rainy", "rainy"),
  CODE_55(55, "Garoa intensa", "rainy", "rainy"),
  CODE_56(56, "Garoa congelante fraca", "weather_mix", "weather_mix"),
  CODE_57(57, "Garoa congelante intensa", "weather_mix", "weather_mix"),
  CODE_61(61, "Chuva fraca", "rainy", "rainy"),
  CODE_63(63, "Chuva moderada", "rainy", "rainy"),
  CODE_65(65, "Chuva forte", "rainy", "rainy"),
  CODE_66(66, "Chuva congelante fraca", "weather_mix", "weather_mix"),
  CODE_67(67, "Chuva congelante forte", "weather_mix", "weather_mix"),
  CODE_71(71, "Neve fraca", "weather_snowy", "weather_snowy"),
  CODE_73(73, "Neve moderada", "weather_snowy", "weather_snowy"),
  CODE_75(75, "Neve forte", "weather_snowy", "weather_snowy"),
  CODE_77(77, "Grãos de neve", "weather_snowy", "weather_snowy"),
  CODE_80(80, "Pancadas de chuva fracas", "rainy", "rainy"),
  CODE_81(81, "Pancadas de chuva moderadas", "rainy", "rainy"),
  CODE_82(82, "Pancadas de chuva violentas", "rainy", "rainy"),
  CODE_85(85, "Pancadas de neve fracas", "weather_snowy", "weather_snowy"),
  CODE_86(86, "Pancadas de neve fortes", "weather_snowy", "weather_snowy"),
  CODE_95(95, "Trovoada", "thunderstorm", "thunderstorm"),
  CODE_96(96, "Trovoada com granizo fraco", "thunderstorm", "thunderstorm"),
  CODE_99(99, "Trovoada com granizo forte", "thunderstorm", "thunderstorm"),
  UNKNOWN(-1, "Condição desconhecida", "cloud", "cloud");
  private final int code; private final String description, day, night;
  WeatherCondition(int code, String description, String day, String night) { this.code=code; this.description=description; this.day=day; this.night=night; }
  public String description() { return description; }
  public String icon(boolean isDay) { return isDay ? day : night; }
  public static WeatherCondition from(int code) { return Arrays.stream(values()).filter(c -> c.code == code).findFirst().orElse(UNKNOWN); }
}
