package com.cezar.dev.airquality.weather;

import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import tools.jackson.databind.JsonNode;

@Component
public class OpenMeteoClient {

	private final RestClient restClient;
	private final String geocodingBaseUrl;
	private final String forecastBaseUrl;

	public OpenMeteoClient(
			RestClient.Builder restClientBuilder,
			@Value("${openmeteo.geocoding.base-url}") String geocodingBaseUrl,
			@Value("${openmeteo.forecast.base-url}") String forecastBaseUrl) {
		this.restClient = restClientBuilder.build();
		this.geocodingBaseUrl = geocodingBaseUrl;
		this.forecastBaseUrl = forecastBaseUrl;
	}

	public List<CityResponse> searchCities(String name) {
		String uri = UriComponentsBuilder.fromUriString(geocodingBaseUrl)
				.path("/v1/search")
				.queryParam("name", name)
				.queryParam("count", 10)
				.queryParam("language", "pt")
				.queryParam("format", "json")
				.encode()
				.toUriString();
		try {
			JsonNode root = restClient.get().uri(uri).retrieve().body(JsonNode.class);
			return parseCityResults(root);
		}
		catch (RestClientResponseException ex) {
			throw new UpstreamUnavailableException();
		}
		catch (ResourceAccessException ex) {
			if (isTimeout(ex)) {
				throw new UpstreamTimeoutException();
			}
			throw new UpstreamUnavailableException();
		}
		catch (Exception ex) {
			throw new UpstreamUnavailableException();
		}
	}

	public OpenMeteoCurrent fetchCurrentWeather(double latitude, double longitude) {
		String uri = UriComponentsBuilder.fromUriString(forecastBaseUrl)
				.path("/v1/forecast")
				.queryParam("latitude", latitude)
				.queryParam("longitude", longitude)
				.queryParam(
						"current",
						"temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,wind_direction_10m,weather_code,is_day")
				.queryParam("timezone", "auto")
				.encode()
				.toUriString();
		try {
			JsonNode root = restClient.get().uri(uri).retrieve().body(JsonNode.class);
			if (root == null || !root.has("current") || root.get("current").isNull()) {
				throw new UpstreamUnavailableException();
			}
			JsonNode current = root.get("current");
			return new OpenMeteoCurrent(
					current.path("time").asText(),
					current.path("temperature_2m").asDouble(),
					current.path("apparent_temperature").asDouble(),
					current.path("relative_humidity_2m").asInt(),
					current.path("wind_speed_10m").asDouble(),
					current.path("wind_direction_10m").asDouble(),
					current.path("weather_code").asInt(),
					current.path("is_day").asInt());
		}
		catch (UpstreamUnavailableException | UpstreamTimeoutException ex) {
			throw ex;
		}
		catch (RestClientResponseException ex) {
			throw new UpstreamUnavailableException();
		}
		catch (ResourceAccessException ex) {
			if (isTimeout(ex)) {
				throw new UpstreamTimeoutException();
			}
			throw new UpstreamUnavailableException();
		}
		catch (Exception ex) {
			throw new UpstreamUnavailableException();
		}
	}

	private List<CityResponse> parseCityResults(JsonNode root) {
		if (root == null || !root.has("results") || !root.get("results").isArray()) {
			return List.of();
		}
		List<CityResponse> cities = new ArrayList<>();
		for (JsonNode result : root.get("results")) {
			String featureCode = result.path("feature_code").asText("");
			if (!featureCode.startsWith("PPL")) {
				continue;
			}
			cities.add(
					new CityResponse(
							result.path("id").asLong(),
							textOrNull(result, "name"),
							textOrNull(result, "admin2"),
							textOrNull(result, "admin1"),
							textOrNull(result, "country"),
							result.path("latitude").asDouble(),
							result.path("longitude").asDouble()));
			if (cities.size() == 5) {
				break;
			}
		}
		return cities;
	}

	private String textOrNull(JsonNode node, String field) {
		JsonNode value = node.get(field);
		if (value == null || value.isNull()) {
			return null;
		}
		return value.asText();
	}

	private boolean isTimeout(Throwable throwable) {
		for (Throwable current = throwable; current != null; current = current.getCause()) {
			if (current instanceof SocketTimeoutException
					|| current instanceof HttpTimeoutException
					|| current instanceof HttpConnectTimeoutException) {
				return true;
			}
		}
		return false;
	}

	public record OpenMeteoCurrent(
			String time,
			double temperature2m,
			double apparentTemperature,
			int relativeHumidity,
			double windSpeed,
			double windDirection,
			int weatherCode,
			int isDay) {
	}
}