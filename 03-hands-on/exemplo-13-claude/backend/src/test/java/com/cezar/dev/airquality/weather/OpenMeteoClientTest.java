package com.cezar.dev.airquality.weather;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@RestClientTest(OpenMeteoClient.class)
class OpenMeteoClientTest {
 @Autowired OpenMeteoClient client;
 @Autowired MockRestServiceServer server;
 static final String CITY="{\"id\":1,\"name\":\"Reiquiavique\",\"latitude\":1,\"longitude\":2,\"feature_code\":\"PPLC\"}";
 static final String AIR="{\"feature_code\":\"AIRP\"}";
 void json(String body){server.expect(anything()).andRespond(withSuccess(body,MediaType.APPLICATION_JSON));}
 @Test @DisplayName("SCN-001 aeroporto descartado") void filter(){json("{\"results\":["+CITY+","+AIR+"]}"); assertThat(client.searchCities("Reykjavik")).extracting(CityResponse::name).containsExactly("Reiquiavique");}
 @Test @DisplayName("SCN-002 limite e ordem") void limit(){String cities=IntStream.range(0,7).mapToObj(i->CITY.replace("\"id\":1","\"id\":"+i)).reduce((a,b)->a+","+b).orElseThrow(); json("{\"results\":["+cities+","+AIR+","+AIR+"]}"); assertThat(client.searchCities("Curitiba")).extracting(CityResponse::id).containsExactly(0L,1L,2L,3L,4L);}
 @Test @DisplayName("SCN-003 resposta sem cidades") void empty(){json("{}"); assertThat(client.searchCities("Xyzwq")).isEmpty();server.reset();json("{\"results\":["+AIR+"]}");assertThat(client.searchCities("Xyzwq")).isEmpty();}
 @Test @DisplayName("SCN-004 parâmetros codificados") void query(){server.expect(queryParam("name","S%C3%A3o%20Jos%C3%A9%2C%20SC%20%26%20%2B")).andExpect(queryParam("count","10")).andExpect(queryParam("language","pt")).andExpect(queryParam("format","json")).andRespond(withSuccess("{}",MediaType.APPLICATION_JSON));client.searchCities("São José, SC & +");server.verify();}
 @Test @DisplayName("SCN-005 condições atuais") void current(){server.expect(queryParam("latitude","-25.42778")).andExpect(queryParam("longitude","-49.27306")).andExpect(queryParam("current","temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,wind_direction_10m,weather_code,is_day")).andExpect(queryParam("timezone","auto")).andRespond(withSuccess("{\"current\":{\"time\":\"2026-12-15T14:30\",\"temperature_2m\":23.4,\"apparent_temperature\":24.1,\"relative_humidity_2m\":65,\"wind_speed_10m\":11.9,\"wind_direction_10m\":45,\"weather_code\":61,\"is_day\":1}}",MediaType.APPLICATION_JSON));assertThat(client.fetchCurrent(-25.42778,-49.27306)).isEqualTo(new OpenMeteoClient.CurrentConditions("2026-12-15T14:30",23.4,24.1,65,11.9,45,61,true));}
 @Test @DisplayName("SCN-006 falhas e dados incompletos") void unavailable(){for(HttpStatus s:new HttpStatus[]{HttpStatus.INTERNAL_SERVER_ERROR,HttpStatus.TOO_MANY_REQUESTS}){server.expect(anything()).andRespond(withStatus(s));assertThatThrownBy(()->client.searchCities("abc")).isInstanceOf(UpstreamUnavailableException.class);server.reset();} json("invalid");assertThatThrownBy(()->client.searchCities("abc")).isInstanceOf(UpstreamUnavailableException.class);server.reset();server.expect(anything()).andRespond(withException(new ConnectException()));assertThatThrownBy(()->client.searchCities("abc")).isInstanceOf(UpstreamUnavailableException.class);server.reset();json("{}");assertThatThrownBy(()->client.fetchCurrent(1,2)).isInstanceOf(UpstreamUnavailableException.class);server.reset();json("{\"results\":[{\"id\":1,\"name\":\"X\",\"longitude\":1,\"feature_code\":\"PPL\"}]}");assertThatThrownBy(()->client.searchCities("abc")).isInstanceOf(UpstreamUnavailableException.class);}
 @Test @DisplayName("SCN-007 tipos de timeout") void timeout(){server.expect(anything()).andRespond(withException(new SocketTimeoutException()));assertThatThrownBy(()->client.searchCities("abc")).isInstanceOf(UpstreamTimeoutException.class);server.reset();server.expect(anything()).andRespond(withException(new HttpTimeoutException("timeout")));assertThatThrownBy(()->client.fetchCurrent(1,2)).isInstanceOf(UpstreamTimeoutException.class);}
}
