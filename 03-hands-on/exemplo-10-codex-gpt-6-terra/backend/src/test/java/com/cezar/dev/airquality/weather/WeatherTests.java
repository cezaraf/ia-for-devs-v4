package com.cezar.dev.airquality.weather;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class WeatherTests {
  MockRestServiceServer server; OpenMeteoClient client; WeatherService service; MockMvc mvc;
  @BeforeEach void setup() { var builder=RestClient.builder(); server=MockRestServiceServer.bindTo(builder).build(); client=new OpenMeteoClient(builder,"https://geo.test","https://weather.test"); service=new WeatherService(client); mvc=MockMvcBuilders.standaloneSetup(new WeatherController(service)).setControllerAdvice(new WeatherExceptionHandler()).build(); }
  @Test void filtersPlacesAndLimitsResults() {
    String places=IntStream.range(0,7).mapToObj(i -> "{\"id\":"+i+",\"name\":\"Cidade\",\"feature_code\":\"PPL\",\"admin1\":\"Santa Catarina\",\"latitude\":-27,\"longitude\":-48}").reduce((a,b)->a+","+b).orElseThrow();
    server.expect(requestTo(org.hamcrest.Matchers.containsString("name=S%C3%A3o"))).andRespond(withSuccess("{\"results\":[{\"feature_code\":\"AIRP\"},"+places+"]}",MediaType.APPLICATION_JSON));
    assertEquals(5,service.cities("São, SC").size()); server.verify();
  }
  @Test void missingResultsIsEmpty() { server.expect(anything()).andRespond(withSuccess("{}",MediaType.APPLICATION_JSON)); assertTrue(service.cities("Paris").isEmpty()); }
  @Test void mapsWeatherAndDirections() { server.expect(anything()).andRespond(withSuccess("{\"current\":{\"time\":\"2026-12-15T14:30\",\"temperature_2m\":23.4,\"apparent_temperature\":24,\"relative_humidity_2m\":65,\"wind_speed_10m\":12,\"wind_direction_10m\":45,\"weather_code\":0,\"is_day\":0}}",MediaType.APPLICATION_JSON)); var weather=service.weather(0d,0d); assertEquals("NE",weather.windDirectionCardinal()); assertEquals("bedtime",weather.icon()); assertEquals("Condição desconhecida",WeatherCondition.from(999).description()); assertEquals("cloud",WeatherCondition.from(999).icon(true)); assertEquals("sunny",WeatherCondition.from(0).icon(true)); }
  @Test void statusAndMalformedJsonBecome502() throws Exception { server.expect(anything()).andRespond(withServerError()); mvc.perform(get("/api/cities").param("name","Paris")).andExpect(status().isBadGateway()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Serviço de clima indisponível.")); }
  @Test void malformedJsonBecomes502() { server.expect(anything()).andRespond(withSuccess("{",MediaType.APPLICATION_JSON)); assertThrows(UpstreamUnavailableException.class,()->service.cities("Paris")); }
  @Test void socketTimeoutBecomes504() { server.expect(anything()).andRespond(request -> { throw new SocketTimeoutException(); }); assertThrows(UpstreamTimeoutException.class,()->service.cities("Paris")); }
  @Test void httpTimeoutBecomes504() throws Exception { server.expect(anything()).andRespond(request -> { throw new HttpTimeoutException("timeout"); }); mvc.perform(get("/api/weather").param("latitude","0").param("longitude","0")).andExpect(status().isGatewayTimeout()).andExpect(jsonPath("$.detail").value("O serviço de clima não respondeu a tempo.")); }
  @Test void validatesParameters() throws Exception { mvc.perform(get("/api/cities")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(WeatherService.NAME_ERROR)); mvc.perform(get("/api/cities").param("name","a")).andExpect(status().isBadRequest()); mvc.perform(get("/api/weather").param("latitude","91").param("longitude","0")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(WeatherService.COORD_ERROR)); mvc.perform(get("/api/weather").param("latitude","abc").param("longitude","0")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(WeatherService.COORD_ERROR)); }
}
