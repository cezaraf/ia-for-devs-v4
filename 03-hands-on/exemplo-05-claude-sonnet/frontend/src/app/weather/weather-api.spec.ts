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

  it('searchCities envia name', () => {
    api.searchCities('São José, SC').subscribe();
    const req = http.expectOne((r) => r.url === '/api/cities');
    expect(req.request.params.get('name')).toBe('São José, SC');
    req.flush([]);
  });

  it('getWeather envia latitude e longitude', () => {
    api.getWeather(-27.6, -48.6).subscribe();
    const req = http.expectOne((r) => r.url === '/api/weather');
    expect(req.request.params.get('latitude')).toBe('-27.6');
    expect(req.request.params.get('longitude')).toBe('-48.6');
    req.flush({});
  });
});
