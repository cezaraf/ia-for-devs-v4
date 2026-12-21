package com.cezar.dev.airquality.weather;

public final class WeatherCondition {

	private WeatherCondition() {
	}

	public record ConditionInfo(String description, String icon) {
	}

	public static ConditionInfo fromCode(int weatherCode, int isDay) {
		boolean day = isDay == 1;
		return switch (weatherCode) {
			case 0 -> new ConditionInfo("Céu limpo", day ? "sunny" : "bedtime");
			case 1 -> new ConditionInfo("Predominantemente limpo", day ? "partly_cloudy_day" : "partly_cloudy_night");
			case 2 -> new ConditionInfo("Parcialmente nublado", day ? "partly_cloudy_day" : "partly_cloudy_night");
			case 3 -> new ConditionInfo("Nublado", "cloud");
			case 45 -> new ConditionInfo("Nevoeiro", "foggy");
			case 48 -> new ConditionInfo("Nevoeiro com geada", "foggy");
			case 51 -> new ConditionInfo("Garoa fraca", "rainy");
			case 53 -> new ConditionInfo("Garoa moderada", "rainy");
			case 55 -> new ConditionInfo("Garoa intensa", "rainy");
			case 56 -> new ConditionInfo("Garoa congelante fraca", "weather_mix");
			case 57 -> new ConditionInfo("Garoa congelante intensa", "weather_mix");
			case 61 -> new ConditionInfo("Chuva fraca", "rainy");
			case 63 -> new ConditionInfo("Chuva moderada", "rainy");
			case 65 -> new ConditionInfo("Chuva forte", "rainy");
			case 66 -> new ConditionInfo("Chuva congelante fraca", "weather_mix");
			case 67 -> new ConditionInfo("Chuva congelante forte", "weather_mix");
			case 71 -> new ConditionInfo("Neve fraca", "weather_snowy");
			case 73 -> new ConditionInfo("Neve moderada", "weather_snowy");
			case 75 -> new ConditionInfo("Neve forte", "weather_snowy");
			case 77 -> new ConditionInfo("Grãos de neve", "weather_snowy");
			case 80 -> new ConditionInfo("Pancadas de chuva fracas", "rainy");
			case 81 -> new ConditionInfo("Pancadas de chuva moderadas", "rainy");
			case 82 -> new ConditionInfo("Pancadas de chuva violentas", "rainy");
			case 85 -> new ConditionInfo("Pancadas de neve fracas", "weather_snowy");
			case 86 -> new ConditionInfo("Pancadas de neve fortes", "weather_snowy");
			case 95 -> new ConditionInfo("Trovoada", "thunderstorm");
			case 96 -> new ConditionInfo("Trovoada com granizo fraco", "thunderstorm");
			case 99 -> new ConditionInfo("Trovoada com granizo forte", "thunderstorm");
			default -> new ConditionInfo("Condição desconhecida", "cloud");
		};
	}

	public static String windDirectionCardinal(double degrees) {
		String[] cardinals = { "N", "NE", "L", "SE", "S", "SO", "O", "NO" };
		int index = (int) Math.round(degrees / 45.0) % 8;
		return cardinals[index];
	}
}