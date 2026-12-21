import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WeatherPanel } from './weather-panel';
import { City, Weather } from './weather.models';

describe('WeatherPanel', () => {
  let fixture: ComponentFixture<WeatherPanel>;
  let http: HttpTestingController;
  let panel: WeatherPanel;

  const cityA: City = {
    id: 1,
    name: 'São José',
    admin2: 'São José',
    admin1: 'Santa Catarina',
    country: 'Brasil',
    latitude: -27.5,
    longitude: -48.5,
  };
  const cityLondon: City = {
    id: 3,
    name: 'Londres',
    admin2: null,
    admin1: 'Inglaterra',
    country: 'Reino Unido',
    latitude: 51.5,
    longitude: -0.12,
  };
  const cityB: City = {
    id: 2,
    name: 'São José',
    admin2: 'Braço do Norte',
    admin1: 'Santa Catarina',
    country: 'Brasil',
    latitude: -28.25,
    longitude: -49.25,
  };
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

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WeatherPanel],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    fixture = TestBed.createComponent(WeatherPanel);
    panel = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  function search(term: string): void {
    const input = fixture.nativeElement.querySelector('#city') as HTMLInputElement;
    input.value = term;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    (fixture.nativeElement.querySelector('button[type="submit"]') as HTMLButtonElement).click();
    fixture.detectChanges();
  }

  function searchByEnter(term: string): void {
    const input = fixture.nativeElement.querySelector('#city') as HTMLInputElement;
    input.value = term;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    fixture.nativeElement
      .querySelector('form')
      .dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();
  }

  function expectCitiesRequest(name: string) {
    return http.expectOne(
      (candidate) => candidate.url === '/api/cities' && candidate.params.get('name') === name,
    );
  }

  function expectWeatherRequest(latitude: string, longitude: string) {
    return http.expectOne(
      (candidate) =>
        candidate.url === '/api/weather' &&
        candidate.params.get('latitude') === latitude &&
        candidate.params.get('longitude') === longitude,
    );
  }

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('shows the initial message when idle', () => {
    expect(text()).toContain('Digite uma cidade para ver o clima agora.');
    expect(text()).toContain('Clima');
  });

  it('rejects short input without any request', () => {
    search('a');

    expect(text()).toContain('Digite ao menos 2 caracteres.');
    http.verify();
  });

  it('rejects blank input without any request', () => {
    search('   ');

    expect(text()).toContain('Digite ao menos 2 caracteres.');
    http.verify();
  });

  it('loads the weather directly when a single city is returned', () => {
    search('Reykjavik');

    expectCitiesRequest('Reykjavik').flush([cityB]);
    expectWeatherRequest('-28.25', '-49.25').flush(weather);
    fixture.detectChanges();

    expect(text()).toContain('São José');
    expect(text()).toContain('23°C');
    expect(text()).toContain('Chuva fraca');
    expect(text()).toContain('24.1°C');
    expect(text()).toContain('65%');
    expect(text()).toContain('12 km/h NE');
    expect(text()).toContain('Atualizado às 14:30 (horário local)');
    expect(fixture.nativeElement.querySelector('app-city-result-list')).toBeNull();
  });

  it('shows the list for multiple cities and loads the chosen one with its coordinates', () => {
    search('São José');

    expectCitiesRequest('São José').flush([cityA, cityB]);
    fixture.detectChanges();

    http.verify();
    const options = fixture.nativeElement.querySelectorAll('app-city-result-list button');
    expect(options.length).toBe(2);
    expect(options[0].textContent).toContain('Santa Catarina, Brasil');
    expect(options[1].textContent).toContain('Braço do Norte — Santa Catarina, Brasil');

    (options[1] as HTMLButtonElement).click();
    fixture.detectChanges();

    expectWeatherRequest('-28.25', '-49.25').flush(weather);
    fixture.detectChanges();

    expect(text()).toContain('23°C');
    expect(fixture.nativeElement.querySelector('app-city-result-list')).toBeNull();
  });

  it('shows the empty message when no city is returned', () => {
    search('Xyzwq');

    expectCitiesRequest('Xyzwq').flush([]);
    fixture.detectChanges();

    expect(text()).toContain('Nenhuma cidade encontrada para "Xyzwq".');
    expect(text()).toContain('Tente "Cidade, UF" ou "Cidade, País".');
    expect(fixture.nativeElement.querySelector('app-weather-error')).toBeNull();
  });

  it('shows the 502 error message and retries the same request', () => {
    search('Curitiba');

    expectCitiesRequest('Curitiba').flush(null, { status: 502, statusText: 'Bad Gateway' });
    fixture.detectChanges();

    expect(text()).toContain('Serviço de clima indisponível. Tente novamente em instantes.');
    expect(text()).toContain('Tentar novamente');

    (fixture.nativeElement.querySelector('app-weather-error button') as HTMLButtonElement).click();
    fixture.detectChanges();

    expectCitiesRequest('Curitiba').flush([cityB]);
    expectWeatherRequest('-28.25', '-49.25').flush(weather);
    fixture.detectChanges();

    expect(text()).toContain('23°C');
  });

  it('shows the 504 timeout message', () => {
    search('Curitiba');

    expectCitiesRequest('Curitiba').flush(null, { status: 504, statusText: 'Gateway Timeout' });
    fixture.detectChanges();

    expect(text()).toContain('O serviço de clima demorou para responder. Tente novamente.');
    expect(text()).toContain('Tentar novamente');
  });

  it('shows the connection message when the backend is unreachable', () => {
    search('Curitiba');

    expectCitiesRequest('Curitiba').flush(null, { status: 0, statusText: 'Unknown Error' });
    fixture.detectChanges();

    expect(text()).toContain('Não foi possível conectar ao servidor.');
  });

  it('shows the ProblemDetail detail for an unexpected 400', () => {
    search('Curitiba');

    expectCitiesRequest('Curitiba').flush(
      { detail: 'O parâmetro name é inválido.' },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();

    expect(text()).toContain('O parâmetro name é inválido.');
  });

  it('keeps only the result of the last concurrent search', () => {
    search('Lond');
    expectCitiesRequest('Lond').flush([cityLondon]);
    // O clima de "Londres" fica carregando; uma nova busca cancela a requisição anterior.
    searchByEnter('São José');

    expectCitiesRequest('São José').flush([cityB]);
    fixture.detectChanges();

    expectWeatherRequest('-28.25', '-49.25').flush(weather);
    fixture.detectChanges();

    expect(text()).toContain('São José');
    expect(text()).toContain('23°C');
    expect(text()).not.toContain('Londres');
    expect(text()).not.toContain('Inglaterra');

    // A requisição de clima de "Londres" foi cancelada pela nova busca; remove-a da fila.
    http.match(
      (candidate) =>
        candidate.url === '/api/weather' && candidate.params.get('latitude') === '51.5',
    );
  });

  it('keeps the previous content while searching', () => {
    search('São José');
    expectCitiesRequest('São José').flush([cityB]);
    expectWeatherRequest('-28.25', '-49.25').flush(weather);
    fixture.detectChanges();

    search('São José');
    fixture.detectChanges();

    expect(text()).toContain('23°C');
    expect(
      (fixture.nativeElement.querySelector('button[type="submit"]') as HTMLButtonElement).disabled,
    ).toBe(true);

    expectCitiesRequest('São José').flush([cityB]);
    expectWeatherRequest('-28.25', '-49.25').flush(weather);
    fixture.detectChanges();
  });
});

describe('WeatherPanel (geolocalização)', () => {
  let fixture: ComponentFixture<WeatherPanel>;
  let http: HttpTestingController;
  let resolvePosition: (position: GeolocationPosition) => void;
  let rejectPosition: (error: GeolocationPositionError) => void;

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

  function installGeolocation(): void {
    const geolocation = {
      getCurrentPosition: (
        success: (position: GeolocationPosition) => void,
        error: (error: GeolocationPositionError) => void,
      ) => {
        resolvePosition = success;
        rejectPosition = error;
      },
    };
    Object.defineProperty(window.navigator, 'geolocation', {
      value: geolocation,
      configurable: true,
    });
  }

  function clickLocate(): void {
    const buttons = fixture.nativeElement.querySelectorAll('button');
    const locate = Array.from(buttons as NodeListOf<HTMLButtonElement>).find((button) =>
      button.textContent?.includes('Usar minha localização'),
    )!;
    locate.click();
    fixture.detectChanges();
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WeatherPanel],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    fixture = TestBed.createComponent(WeatherPanel);
    http = TestBed.inject(HttpTestingController);
    installGeolocation();
    fixture.detectChanges();
  });

  afterEach(() => {
    http.verify();
    delete (window.navigator as unknown as Record<string, unknown>)['geolocation'];
  });

  it('loads the weather for the current position showing "Sua localização"', () => {
    clickLocate();

    const locateButton = fixture.nativeElement.querySelectorAll('button');
    const button = Array.from(locateButton as NodeListOf<HTMLButtonElement>).find((b) =>
      b.textContent?.includes('Localizando'),
    );
    expect(button).toBeTruthy();

    resolvePosition({
      coords: { latitude: -27.55, longitude: -48.55 },
    } as GeolocationPosition);
    fixture.detectChanges();

    const request = http.expectOne(
      (candidate) =>
        candidate.url === '/api/weather' &&
        candidate.params.get('latitude') === '-27.55' &&
        candidate.params.get('longitude') === '-48.55',
    );
    request.flush(weather);
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Sua localização');
    expect(text).toContain('-27.55, -48.55');
  });

  it('shows the denied permission message and keeps manual search working', () => {
    clickLocate();

    rejectPosition({ code: 1, PERMISSION_DENIED: 1 } as GeolocationPositionError);
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Permissão de localização negada. Busque pelo nome da cidade.');
    expect(fixture.nativeElement.querySelector('app-weather-error')).toBeNull();

    const input = fixture.nativeElement.querySelector('#city') as HTMLInputElement;
    input.value = 'Curitiba';
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    (fixture.nativeElement.querySelector('button[type="submit"]') as HTMLButtonElement).click();
    fixture.detectChanges();

    http.expectOne(
      (candidate) => candidate.url === '/api/cities' && candidate.params.get('name') === 'Curitiba',
    );
  });

  it('shows the unavailable message when geolocation times out', () => {
    clickLocate();

    rejectPosition({ code: 3, TIMEOUT: 3 } as GeolocationPositionError);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Não foi possível obter sua localização.',
    );
  });

  it('shows the unavailable message when the browser has no geolocation support', () => {
    delete (window.navigator as unknown as Record<string, unknown>)['geolocation'];

    clickLocate();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Não foi possível obter sua localização.',
    );
  });
});
