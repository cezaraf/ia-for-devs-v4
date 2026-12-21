package com.cezar.dev.airquality.weather;

/**
 * Candidato de cidade retornado por {@code GET /api/cities}.
 */
public record CityResponse(
        long id,
        String name,
        String admin2,
        String admin1,
        String country,
        double latitude,
        double longitude) {
}
