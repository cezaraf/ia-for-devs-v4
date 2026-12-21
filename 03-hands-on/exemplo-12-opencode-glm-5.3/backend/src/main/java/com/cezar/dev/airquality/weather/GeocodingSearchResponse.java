package com.cezar.dev.airquality.weather;

import java.util.List;

/**
 * Resposta bruta do Geocoding da Open-Meteo ({@code /v1/search}).
 */
public record GeocodingSearchResponse(List<GeocodingResult> results) {
}
