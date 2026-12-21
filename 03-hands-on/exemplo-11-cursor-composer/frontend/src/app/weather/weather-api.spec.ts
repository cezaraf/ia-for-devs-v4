import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { WeatherApi } from './weather-api';

describe('WeatherApi', () => {
  let api: WeatherApi;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    api = TestBed.inject(WeatherApi);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('searchCities envia name para /api/cities', () => {
    api.searchCities('São José, SC').subscribe();
    const req = http.expectOne((r) => r.url === '/api/cities');
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('name')).toBe('São José, SC');
    req.flush([]);
  });

  it('getWeather envia latitude e longitude para /api/weather', () => {
    api.getWeather(-27.61528, -48.6275).subscribe();
    const req = http.expectOne((r) => r.url === '/api/weather');
    expect(req.request.params.get('latitude')).toBe('-27.61528');
    expect(req.request.params.get('longitude')).toBe('-48.6275');
    req.flush({});
  });
});
