import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withFetch } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { WeatherApi } from './weather-api';

describe('WeatherApi', () => {
  let api: WeatherApi;
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      providers: [provideHttpClient(withFetch()), provideHttpClientTesting()],
    });

    api = TestBed.inject(WeatherApi);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  it('searchCities chama /api/cities com o parâmetro name', () => {
    api.searchCities('Curitiba').subscribe();

    const req = httpTesting.expectOne(
      (r) => r.url === '/api/cities',
      'requisição para /api/cities'
    );
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('name')).toBe('Curitiba');
    req.flush([]);
  });

  it('getWeather chama /api/weather com latitude e longitude', () => {
    api.getWeather(-25.43, -49.27).subscribe();

    const req = httpTesting.expectOne((r) => r.url === '/api/weather');
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('latitude')).toBe('-25.43');
    expect(req.request.params.get('longitude')).toBe('-49.27');
    req.flush({
      observedAt: '2026-12-15T14:30',
      temperature: 23.4,
      apparentTemperature: 24.1,
      relativeHumidity: 65,
      windSpeed: 11.9,
      windDirectionCardinal: 'NE',
      weatherCode: 61,
      description: 'Chuva fraca',
      icon: 'rainy',
    });
  });

  afterEach(() => {
    httpTesting.verify();
  });
});
