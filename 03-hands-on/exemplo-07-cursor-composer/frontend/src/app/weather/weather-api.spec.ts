import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { WeatherApi } from './weather-api';

describe('WeatherApi', () => {
  let api: WeatherApi;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [WeatherApi, provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(WeatherApi);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('searches cities with name param', () => {
    api.searchCities('Curitiba').subscribe();
    const req = http.expectOne((r) => r.url === '/api/cities');
    expect(req.request.params.get('name')).toBe('Curitiba');
    req.flush([]);
  });

  it('loads weather with coordinates', () => {
    api.getWeather(-25.4, -49.3).subscribe();
    const req = http.expectOne((r) => r.url === '/api/weather');
    expect(req.request.params.get('latitude')).toBe('-25.4');
    expect(req.request.params.get('longitude')).toBe('-49.3');
    req.flush({
      observedAt: '2026-12-15T14:30',
      temperature: 20,
      apparentTemperature: 20,
      relativeHumidity: 50,
      windSpeed: 10,
      windDirectionCardinal: 'N',
      weatherCode: 0,
      description: 'Céu limpo',
      icon: 'sunny',
    });
  });
});