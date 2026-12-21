package com.cezar.dev.airquality.weather;

import java.util.*; import org.springframework.stereotype.Service;
@Service public class WeatherService {
 private final OpenMeteoClient client; WeatherService(OpenMeteoClient client){this.client=client;}
 public List<CityResponse> cities(String name){if(name==null||name.trim().length()<2||name.trim().length()>100)throw new IllegalArgumentException("O parâmetro 'name' deve ter entre 2 e 100 caracteres."); return client.cities(name.trim()).stream().map(c->new CityResponse(c.id(),c.name(),c.admin2(),c.admin1(),c.country(),c.latitude(),c.longitude())).toList();}
 public WeatherResponse weather(Double lat,Double lon){if(lat==null||lon==null||!Double.isFinite(lat)||!Double.isFinite(lon)||lat < -90||lat>90||lon < -180||lon>180)throw new IllegalArgumentException("Os parâmetros 'latitude' (-90 a 90) e 'longitude' (-180 a 180) são obrigatórios."); var c=client.weather(lat,lon); var condition=WeatherCondition.of(c.code()); String[] directions={"N","NE","L","SE","S","SO","O","NO"}; return new WeatherResponse(c.time(),c.temperature(),c.apparent(),c.humidity(),c.speed(),directions[Math.floorMod((int)Math.round(c.direction()/45),8)],c.code(),condition.description,c.day()==1?condition.day:condition.night);}
}