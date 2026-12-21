import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { WeatherPanel } from './weather-panel';
import { City, Weather } from './weather.models';

const city = (id: number, name = 'Curitiba', admin2: string | null = null): City => ({
  id,
  name,
  admin2,
  admin1: 'Paraná',
  country: 'Brasil',
  latitude: -25.4 + id,
  longitude: -49.2,
});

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

describe('WeatherPanel', () => {
  let fixture: ComponentFixture<WeatherPanel>;
  let http: HttpTestingController;
  let el: HTMLElement;

  const search = async (text: string) => {
    const input = el.querySelector('input') as HTMLInputElement;
    input.value = text;
    input.dispatchEvent(new Event('input'));
    (el.querySelector('button[type=submit]') as HTMLButtonElement).click();
    await fixture.whenStable();
  };
  const settle = async () => {
    await fixture.whenStable();
  };

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [WeatherPanel],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(WeatherPanel);
    http = TestBed.inject(HttpTestingController);
    el = fixture.nativeElement;
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  it('mostra estado inicial', () => {
    expect(el.textContent).toContain('Digite uma cidade para ver o clima agora.');
  });

  it('valida sem requisição', async () => {
    await search(' a ');
    http.expectNone(() => true);
    expect(el.textContent).toContain('Digite ao menos 2 caracteres.');
    expect(el.querySelector('input')?.getAttribute('aria-invalid')).toBe('true');
  });

  it('1 resultado carrega o clima direto', async () => {
    await search('Curitiba');
    http.expectOne((r) => r.url === '/api/cities').flush([city(1)]);
    await settle();
    const req = http.expectOne((r) => r.url === '/api/weather');
    expect(req.request.params.get('latitude')).toBe('-24.4');
    req.flush(weather);
    await settle();
    expect(el.querySelector('app-city-result-list')).toBeNull();
    expect(el.querySelector('app-weather-card')?.textContent).toContain('23°C');
    expect(el.querySelector('app-weather-card')?.textContent).toContain('12 km/h NE');
    expect(el.querySelector('app-weather-card')?.textContent).toContain('14:30');
  });

  it('>1 resultado mostra lista e só carrega ao escolher', async () => {
    await search('São José');
    http.expectOne((r) => r.url === '/api/cities').flush([city(1, 'São José'), city(2, 'São José', 'Braço do Norte')]);
    await settle();
    http.expectNone((r) => r.url === '/api/weather');
    const buttons = el.querySelectorAll('app-city-result-list button');
    expect(buttons.length).toBe(2);
    expect(buttons[1].textContent).toContain('Braço do Norte — Paraná, Brasil');
    (buttons[1] as HTMLButtonElement).click();
    await settle();
    const req = http.expectOne((r) => r.url === '/api/weather');
    expect(req.request.params.get('latitude')).toBe('-23.4');
    req.flush(weather);
  });

  it('[] mostra mensagem de vazio', async () => {
    await search('Xyzwq');
    http.expectOne((r) => r.url === '/api/cities').flush([]);
    await settle();
    expect(el.textContent).toContain('Nenhuma cidade encontrada para "Xyzwq".');
    expect(el.querySelector('[role=alert]')).toBeNull();
  });

  it('erro 502 mostra WeatherError e tentar novamente repete', async () => {
    await search('Curitiba');
    http
      .expectOne((r) => r.url === '/api/cities')
      .flush({ detail: 'x' }, { status: 502, statusText: 'Bad Gateway' });
    await settle();
    const alert = el.querySelector('[role=alert]');
    expect(alert?.textContent).toContain('Serviço de clima indisponível. Tente novamente em instantes.');
    (alert?.querySelector('button') as HTMLButtonElement).click();
    await settle();
    http.expectOne((r) => r.url === '/api/cities').flush([]);
  });

  it('504 e status 0 têm mensagens próprias', async () => {
    await search('Curitiba');
    http.expectOne((r) => r.url === '/api/cities').flush(null, { status: 504, statusText: 'x' });
    await settle();
    expect(el.textContent).toContain('O serviço de clima demorou para responder.');
    (el.querySelector('[role=alert] button') as HTMLButtonElement).click();
    http.expectOne((r) => r.url === '/api/cities').error(new ProgressEvent('error'));
    await settle();
    expect(el.textContent).toContain('Não foi possível conectar ao servidor.');
  });
});
