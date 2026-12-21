package com.cezar.dev.airquality.weather;

public record CityResponse(
        long id,
        String name,
        String admin2,
        String admin1,
        String country,
        double latitude,
        double longitude) {
}
