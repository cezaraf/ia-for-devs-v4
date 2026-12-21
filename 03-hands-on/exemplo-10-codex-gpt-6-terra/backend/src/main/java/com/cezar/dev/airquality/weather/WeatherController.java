package com.cezar.dev.airquality.weather;

import java.util.List;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class WeatherController {
  private final WeatherService service;
  public WeatherController(WeatherService service) { this.service=service; }
  @GetMapping("/cities") public List<CityResponse> cities(@RequestParam(required=false) String name) { return service.cities(name); }
  @GetMapping("/weather") public WeatherResponse weather(@RequestParam(required=false) Double latitude, @RequestParam(required=false) Double longitude) { return service.weather(latitude,longitude); }
}
