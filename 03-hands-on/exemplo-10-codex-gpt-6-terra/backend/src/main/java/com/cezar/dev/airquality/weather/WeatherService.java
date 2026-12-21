package com.cezar.dev.airquality.weather;

import java.util.List;
import org.springframework.stereotype.Service;
@Service
public class WeatherService {
  public static final String NAME_ERROR="O parâmetro 'name' deve ter entre 2 e 100 caracteres.";
  public static final String COORD_ERROR="Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios.";
  private final OpenMeteoClient client;
  public WeatherService(OpenMeteoClient client) { this.client=client; }
  public List<CityResponse> cities(String name) { if(name==null || name.trim().length()<2 || name.trim().length()>100) throw new IllegalArgumentException(NAME_ERROR); return client.cities(name.trim()); }
  public WeatherResponse weather(Double lat, Double lon) {
    if(lat==null || lon==null || !Double.isFinite(lat) || !Double.isFinite(lon) || lat < -90 || lat > 90 || lon < -180 || lon > 180) throw new IllegalArgumentException(COORD_ERROR);
    var c=client.current(lat,lon); var condition=WeatherCondition.from(c.weather_code());
    String[] directions={"N","NE","L","SE","S","SO","O","NO"};
    return new WeatherResponse(c.time(),c.temperature_2m(),c.apparent_temperature(),c.relative_humidity_2m(),c.wind_speed_10m(),directions[Math.floorMod(Math.round(c.wind_direction_10m()/45),8)],c.weather_code(),condition.description(),condition.icon(c.is_day()==1));
  }
}
