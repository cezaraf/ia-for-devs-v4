import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { WeatherApi } from './weather-api';

describe('WeatherApi', () => {
  let api: WeatherApi;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(WeatherApi);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('SCN-022 busca cidades por URL relativa /api/cities com o parâmetro name', () => {
    api.searchCities('São José, SC').subscribe();
    const req = http.expectOne((r) => r.url === '/api/cities');
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('name')).toBe('São José, SC');
    req.flush([]);
  });

  it('SCN-023 busca clima por URL relativa /api/weather com latitude e longitude', () => {
    api.getWeather(-27.61528, -48.6275).subscribe();
    const req = http.expectOne((r) => r.url === '/api/weather');
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('latitude')).toBe('-27.61528');
    expect(req.request.params.get('longitude')).toBe('-48.6275');
    req.flush({});
  });
});
