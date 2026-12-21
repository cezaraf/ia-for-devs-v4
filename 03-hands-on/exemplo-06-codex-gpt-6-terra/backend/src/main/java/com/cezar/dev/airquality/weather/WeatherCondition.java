package com.cezar.dev.airquality.weather;
public enum WeatherCondition {
C0(0, "Céu limpo", "sunny", "bedtime"),
C1(1, "Predominantemente limpo", "partly_cloudy_day", "partly_cloudy_night"),
C2(2, "Parcialmente nublado", "partly_cloudy_day", "partly_cloudy_night"),
C3(3, "Nublado", "cloud", "cloud"),
C45(45, "Nevoeiro", "foggy", "foggy"),
C48(48, "Nevoeiro com geada", "foggy", "foggy"),
C51(51, "Garoa fraca", "rainy", "rainy"),
C53(53, "Garoa moderada", "rainy", "rainy"),
C55(55, "Garoa intensa", "rainy", "rainy"),
C56(56, "Garoa congelante fraca", "weather_mix", "weather_mix"),
C57(57, "Garoa congelante intensa", "weather_mix", "weather_mix"),
C61(61, "Chuva fraca", "rainy", "rainy"),
C63(63, "Chuva moderada", "rainy", "rainy"),
C65(65, "Chuva forte", "rainy", "rainy"),
C66(66, "Chuva congelante fraca", "weather_mix", "weather_mix"),
C67(67, "Chuva congelante forte", "weather_mix", "weather_mix"),
C71(71, "Neve fraca", "weather_snowy", "weather_snowy"),
C73(73, "Neve moderada", "weather_snowy", "weather_snowy"),
C75(75, "Neve forte", "weather_snowy", "weather_snowy"),
C77(77, "Grãos de neve", "weather_snowy", "weather_snowy"),
C80(80, "Pancadas de chuva fracas", "rainy", "rainy"),
C81(81, "Pancadas de chuva moderadas", "rainy", "rainy"),
C82(82, "Pancadas de chuva violentas", "rainy", "rainy"),
C85(85, "Pancadas de neve fracas", "weather_snowy", "weather_snowy"),
C86(86, "Pancadas de neve fortes", "weather_snowy", "weather_snowy"),
C95(95, "Trovoada", "thunderstorm", "thunderstorm"),
C96(96, "Trovoada com granizo fraco", "thunderstorm", "thunderstorm"),
C99(99, "Trovoada com granizo forte", "thunderstorm", "thunderstorm"), UNKNOWN(-1,"Condição desconhecida","cloud","cloud");
 public final int code; public final String description, day, night;
 WeatherCondition(int code,String description,String day,String night){this.code=code;this.description=description;this.day=day;this.night=night;}
 public static WeatherCondition of(int code){for(var c:values()) if(c.code==code)return c; return UNKNOWN;}
}