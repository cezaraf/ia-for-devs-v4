package com.cezar.dev.airquality.weather;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Item bruto de {@code results[]} do Geocoding da Open-Meteo.
 */
public record GeocodingResult(
        long id,
        String name,
        @JsonProperty("feature_code") String featureCode,
        String admin2,
        String admin1,
        String country,
        double latitude,
        double longitude) {
}
