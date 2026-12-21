package com.cezar.dev.airquality.weather;

import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import com.fasterxml.jackson.annotation.JsonProperty;
@Component public class OpenMeteoClient {
 private final RestClient client; private final String geo, forecast;
 public OpenMeteoClient(RestClient.Builder builder,@Value("${openmeteo.geocoding.base-url}") String geo,@Value("${openmeteo.forecast.base-url}") String forecast){this.client=builder.build();this.geo=geo;this.forecast=forecast;}
 record Place(Long id,String name,@JsonProperty("feature_code") String featureCode,String admin2,String admin1,String country,Double latitude,Double longitude) {}
 record Places(List<Place> results) {}
 record Current(String time,@JsonProperty("temperature_2m") Double temperature,@JsonProperty("apparent_temperature") Double apparent,@JsonProperty("relative_humidity_2m") Integer humidity,@JsonProperty("wind_speed_10m") Double speed,@JsonProperty("wind_direction_10m") Double direction,@JsonProperty("weather_code") Integer code,@JsonProperty("is_day") Integer day) {}
 record Forecast(Current current) {}
 public List<Place> cities(String name){try {var data=client.get().uri(geo+"/v1/search", b->b.queryParam("name",name).queryParam("count",10).queryParam("language","pt").queryParam("format","json").build()).retrieve().body(Places.class); if(data==null) throw new UpstreamUnavailableException(); return data.results()==null?List.of():data.results().stream().filter(x->x.featureCode()!=null&&x.featureCode().startsWith("PPL")).limit(5).toList();} catch(Exception e){throw translate(e);} }
 public Current weather(double lat,double lon){try {var data=client.get().uri(forecast+"/v1/forecast", b->b.queryParam("latitude",lat).queryParam("longitude",lon).queryParam("current","temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,wind_direction_10m,weather_code,is_day").queryParam("timezone","auto").build()).retrieve().body(Forecast.class); if(data==null||data.current()==null)throw new UpstreamUnavailableException(); var c=data.current(); if(c.time()==null||c.temperature()==null||c.apparent()==null||c.humidity()==null||c.speed()==null||c.direction()==null||c.code()==null||c.day()==null)throw new UpstreamUnavailableException(); return c;} catch(Exception e){throw translate(e);} }
 private RuntimeException translate(Exception e){for(Throwable t=e;t!=null;t=t.getCause())if(t instanceof java.net.SocketTimeoutException || t instanceof java.net.http.HttpTimeoutException)return new UpstreamTimeoutException();return new UpstreamUnavailableException();}
}