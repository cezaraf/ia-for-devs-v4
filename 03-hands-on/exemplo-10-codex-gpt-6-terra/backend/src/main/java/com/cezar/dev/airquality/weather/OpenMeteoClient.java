package com.cezar.dev.airquality.weather;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OpenMeteoClient {
  private final RestClient client; private final String geocoding, forecast;
  public OpenMeteoClient(RestClient.Builder builder, @Value("${openmeteo.geocoding.base-url}") String geocoding, @Value("${openmeteo.forecast.base-url}") String forecast) { this.client=builder.build(); this.geocoding=geocoding; this.forecast=forecast; }
  record Geocoding(List<Place> results) {}
  record Place(Long id, String name, String feature_code, String admin2, String admin1, String country, Double latitude, Double longitude) {}
  record Forecast(Current current) {}
  record Current(String time, Double temperature_2m, Double apparent_temperature, Integer relative_humidity_2m, Double wind_speed_10m, Double wind_direction_10m, Integer weather_code, Integer is_day) {}
  public List<CityResponse> cities(String query) {
    try {
      // The provider searches names; qualifiers are matched locally against returned administrative fields.
      String[] parts = query.split(",", 2); String name = parts[0].trim(); String qualifier = parts.length > 1 ? expandState(parts[1].trim()) : "";
      if (name.length() < 2) return List.of();
      Geocoding body=client.get().uri(geocoding, b -> b.path("/v1/search").queryParam("name",name).queryParam("count",10).queryParam("language","pt").queryParam("format","json").build()).retrieve().body(Geocoding.class);
      if (body==null) throw new UpstreamUnavailableException();
      if (body.results()==null) return List.of();
      return body.results().stream().filter(x -> x != null && x.feature_code()!=null && x.feature_code().startsWith("PPL"))
        .filter(x -> qualifier.isEmpty() || matches(qualifier, x.admin2()) || matches(qualifier, x.admin1()) || matches(qualifier, x.country()))
        .map(x -> { if(x.id()==null || x.name()==null || x.latitude()==null || x.longitude()==null) throw new UpstreamUnavailableException(); return new CityResponse(x.id(),x.name(),x.admin2(),x.admin1(),x.country(),x.latitude(),x.longitude()); }).limit(5).toList();
    } catch (ResourceAccessException e) { throw translate(e); } catch (RestClientException e) { throw new UpstreamUnavailableException(); }
  }
  private String expandState(String value) {
    return switch (value.toUpperCase(java.util.Locale.ROOT)) {
      case "AC" -> "Acre"; case "AL" -> "Alagoas"; case "AP" -> "Amapá"; case "AM" -> "Amazonas"; case "BA" -> "Bahia"; case "CE" -> "Ceará"; case "DF" -> "Distrito Federal"; case "ES" -> "Espírito Santo"; case "GO" -> "Goiás"; case "MA" -> "Maranhão"; case "MT" -> "Mato Grosso"; case "MS" -> "Mato Grosso do Sul"; case "MG" -> "Minas Gerais"; case "PA" -> "Pará"; case "PB" -> "Paraíba"; case "PR" -> "Paraná"; case "PE" -> "Pernambuco"; case "PI" -> "Piauí"; case "RJ" -> "Rio de Janeiro"; case "RN" -> "Rio Grande do Norte"; case "RS" -> "Rio Grande do Sul"; case "RO" -> "Rondônia"; case "RR" -> "Roraima"; case "SC" -> "Santa Catarina"; case "SP" -> "São Paulo"; case "SE" -> "Sergipe"; case "TO" -> "Tocantins"; default -> value;
    };
  }
  private boolean matches(String q, String field) { return field != null && java.text.Normalizer.normalize(field, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(java.util.Locale.ROOT).contains(java.text.Normalizer.normalize(q, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(java.util.Locale.ROOT)); }
  public Current current(double latitude, double longitude) {
    try {
      Forecast body=client.get().uri(forecast, b -> b.path("/v1/forecast").queryParam("latitude",latitude).queryParam("longitude",longitude).queryParam("current","temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,wind_direction_10m,weather_code,is_day").queryParam("timezone","auto").build()).retrieve().body(Forecast.class);
      Current c=body==null?null:body.current();
      if(c==null || c.time()==null || c.temperature_2m()==null || c.apparent_temperature()==null || c.relative_humidity_2m()==null || c.wind_speed_10m()==null || c.wind_direction_10m()==null || c.weather_code()==null || c.is_day()==null) throw new UpstreamUnavailableException();
      try { LocalDateTime.parse(c.time()); } catch (RuntimeException e) { throw new UpstreamUnavailableException(); }
      return c;
    } catch (ResourceAccessException e) { throw translate(e); } catch (RestClientException e) { throw new UpstreamUnavailableException(); }
  }
  private RuntimeException translate(ResourceAccessException e) { for(Throwable c=e; c!=null; c=c.getCause()) if(c instanceof SocketTimeoutException || c instanceof HttpTimeoutException) return new UpstreamTimeoutException(); return new UpstreamUnavailableException(); }
}
