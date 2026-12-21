import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { WeatherApi } from './weather-api';
import { City, Weather } from './weather.models';
import { WeatherPanel } from './weather-panel';

describe('WeatherPanel', () => {
  let fixture: ComponentFixture<WeatherPanel>;
  let weatherApi: {
    searchCities: ReturnType<typeof vi.fn>;
    getWeather: ReturnType<typeof vi.fn>;
  };

  const curitiba: City = {
    id: 1,
    name: 'Curitiba',
    admin2: 'Curitiba',
    admin1: 'Paraná',
    country: 'Brasil',
    latitude: -25,
    longitude: -49,
  };

  const sampleWeather: Weather = {
    observedAt: '2026-12-15T14:30',
    temperature: 22.4,
    apparentTemperature: 22,
    relativeHumidity: 60,
    windSpeed: 12,
    windDirectionCardinal: 'NE',
    weatherCode: 61,
    description: 'Chuva fraca',
    icon: 'rainy',
  };

  beforeEach(async () => {
    weatherApi = {
      searchCities: vi.fn(),
      getWeather: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [WeatherPanel],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: WeatherApi, useValue: weatherApi },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(WeatherPanel);
    fixture.detectChanges();
  });

  it('does not call API when search validation fails in CitySearch', () => {
    const button = fixture.nativeElement.querySelector(
      'button[type="button"]',
    ) as HTMLButtonElement;
    button.click();
    fixture.detectChanges();
    expect(weatherApi.searchCities).not.toHaveBeenCalled();
  });

  it('loads weather directly when one city is returned', () => {
    weatherApi.searchCities.mockReturnValue(of([curitiba]));
    weatherApi.getWeather.mockReturnValue(of(sampleWeather));

    fixture.componentInstance['onSearchSubmitted']('Reykjavik');
    fixture.detectChanges();

    expect(weatherApi.getWeather).toHaveBeenCalledWith(-25, -49);
    expect(fixture.nativeElement.textContent).toContain('Chuva fraca');
  });

  it('shows list when multiple cities are returned', () => {
    weatherApi.searchCities.mockReturnValue(of([curitiba, { ...curitiba, id: 2, name: 'Outra' }]));

    fixture.componentInstance['onSearchSubmitted']('São José');
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('app-city-result-list button').length).toBe(2);
    expect(weatherApi.getWeather).not.toHaveBeenCalled();
  });

  it('shows empty state for no results', () => {
    weatherApi.searchCities.mockReturnValue(of([]));

    fixture.componentInstance['onSearchSubmitted']('Xyzwq');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Nenhuma cidade encontrada');
  });

  it('shows server error and retries last request', () => {
    weatherApi.searchCities
      .mockReturnValueOnce(
        throwError(() => new HttpErrorResponse({ status: 502, statusText: 'Bad Gateway' })),
      )
      .mockReturnValueOnce(of([]));

    fixture.componentInstance['onSearchSubmitted']('Curitiba');
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('indisponível');

    const retry = fixture.nativeElement.querySelector('app-weather-error button') as HTMLButtonElement;
    retry.click();
    fixture.detectChanges();
    expect(weatherApi.searchCities).toHaveBeenCalledTimes(2);
  });
});