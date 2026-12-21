import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { WeatherApi } from './weather-api';
import { City, Weather } from './weather.models';

describe('WeatherApi', () => {
  let api: WeatherApi;
  let http: HttpTestingController;

  const cities: City[] = [
    {
      id: 3448744,
      name: 'São José',
      admin2: 'São José',
      admin1: 'Santa Catarina',
      country: 'Brasil',
      latitude: -27.61528,
      longitude: -48.6275,
    },
  ];

  const weather: Weather = {
    observedAt: '2026-12-15T14:30',
    temperature: 23.4,
    apparentTemperature: 24.1,
    relativeHumidity: 65,
    windSpeed: 11.9,
    windDirectionCardinal: 'NE',
    weatherCode: 61,
    description: 'Chuva fraca',
    icon: 'rainy',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(WeatherApi);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('searches cities on relative URL /api/cities with the name param', () => {
    let result: City[] | undefined;
    api.searchCities('São José').subscribe((response) => (result = response));

    const request = http.expectOne(
      (candidate) => candidate.url === '/api/cities' && candidate.params.get('name') === 'São José',
    );
    expect(request.request.method).toBe('GET');
    request.flush(cities);

    expect(result).toEqual(cities);
  });

  it('loads current weather on relative URL /api/weather with latitude and longitude', () => {
    let result: Weather | undefined;
    api.getWeather(-27.61528, -48.6275).subscribe((response) => (result = response));

    const request = http.expectOne(
      (candidate) =>
        candidate.url === '/api/weather' &&
        candidate.params.get('latitude') === '-27.61528' &&
        candidate.params.get('longitude') === '-48.6275',
    );
    expect(request.request.method).toBe('GET');
    request.flush(weather);

    expect(result).toEqual(weather);
  });
});
