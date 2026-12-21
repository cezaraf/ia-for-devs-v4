import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { WeatherPanel } from './weather-panel';
import { City, Weather } from './weather.models';

const curitiba: City = {
  id: 1, name: 'Curitiba', admin2: 'Curitiba', admin1: 'Paraná', country: 'Brasil',
  latitude: -25.4, longitude: -49.2,
};
const outra: City = { ...curitiba, id: 2, admin2: 'Outro', latitude: -1, longitude: -2 };
const weather: Weather = {
  observedAt: '2026-12-15T14:30', temperature: 23.4, apparentTemperature: 24.1,
  relativeHumidity: 65, windSpeed: 11.9, windDirectionCardinal: 'NE', weatherCode: 61,
  description: 'Chuva fraca', icon: 'rainy',
};

describe('WeatherPanel', () => {
  let fixture: ComponentFixture<WeatherPanel>;
  let http: HttpTestingController;
  let el: HTMLElement;

  const text = () => el.textContent ?? '';

  async function settle() {
    fixture.detectChanges();
    await fixture.whenStable();
  }

  async function search(value: string) {
    const input = el.querySelector('input') as HTMLInputElement;
    input.value = value;
    input.dispatchEvent(new Event('input'));
    // submit direto no form: com a busca em andamento o botão fica desabilitado
    el.querySelector('form')!.dispatchEvent(new Event('submit', { cancelable: true }));
    await settle();
  }

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [WeatherPanel],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(WeatherPanel);
    http = TestBed.inject(HttpTestingController);
    el = fixture.nativeElement;
    await settle();
  });

  afterEach(() => http.verify());

  it('mostra mensagem inicial', () => {
    expect(text()).toContain('Digite uma cidade para ver o clima agora.');
  });

  it('valida sem requisição', async () => {
    for (const v of ['', '   ', 'a']) {
      await search(v);
      expect(text()).toContain('Digite ao menos 2 caracteres.');
      expect(el.querySelector('input')?.getAttribute('aria-invalid')).toBe('true');
    }
    http.expectNone(() => true);
  });

  it('1 resultado carrega o clima direto', async () => {
    await search('Curitiba');
    http.expectOne((r) => r.url === '/api/cities').flush([curitiba]);
    await settle();
    expect(el.querySelector('app-weather-skeleton')).toBeTruthy();
    const req = http.expectOne((r) => r.url === '/api/weather');
    expect(req.request.params.get('latitude')).toBe('-25.4');
    req.flush(weather);
    await settle();
    expect(text()).toContain('Curitiba');
    expect(text()).toContain('Paraná, Brasil');
    expect(text()).toContain('23°C');
    expect(text()).toContain('12 km/h NE');
    expect(text()).toContain('Atualizado às 14:30 (horário local)');
  });

  it('mais de 1 resultado mostra lista e só carrega o clima ao escolher', async () => {
    await search('Curitiba');
    http.expectOne((r) => r.url === '/api/cities').flush([curitiba, outra]);
    await settle();
    http.expectNone((r) => r.url === '/api/weather');
    const buttons = el.querySelectorAll('app-city-result-list button');
    expect(buttons.length).toBe(2);
    expect(buttons[1].textContent).toContain('Outro — Paraná, Brasil');
    (buttons[1] as HTMLButtonElement).click();
    await settle();
    const req = http.expectOne((r) => r.url === '/api/weather');
    expect(req.request.params.get('latitude')).toBe('-1');
    req.flush(weather);
  });

  it('lista vazia mostra mensagem sem erro', async () => {
    await search('Xyzwq');
    http.expectOne((r) => r.url === '/api/cities').flush([]);
    await settle();
    expect(text()).toContain('Nenhuma cidade encontrada para "Xyzwq".');
    expect(el.querySelector('app-weather-error')).toBeNull();
  });

  it('erro 502 mostra mensagem e "Tentar novamente" repete a requisição', async () => {
    await search('Curitiba');
    http.expectOne((r) => r.url === '/api/cities').flush({}, { status: 502, statusText: 'Bad Gateway' });
    await settle();
    expect(text()).toContain('Serviço de clima indisponível. Tente novamente em instantes.');
    (el.querySelector('app-weather-error button') as HTMLButtonElement).click();
    await settle();
    const retry = http.expectOne((r) => r.url === '/api/cities');
    expect(retry.request.params.get('name')).toBe('Curitiba');
    retry.flush([]);
  });

  it('mensagens de 504 e backend inacessível', async () => {
    await search('Curitiba');
    http.expectOne((r) => r.url === '/api/cities').flush({}, { status: 504, statusText: 'Gateway Timeout' });
    await settle();
    expect(text()).toContain('O serviço de clima demorou para responder. Tente novamente.');
    (el.querySelector('app-weather-error button') as HTMLButtonElement).click();
    await settle();
    http.expectOne((r) => r.url === '/api/cities').error(new ProgressEvent('error'));
    await settle();
    expect(text()).toContain('Não foi possível conectar ao servidor.');
  });

  it('só o resultado da última busca aparece', async () => {
    await search('Curitiba');
    const first = http.expectOne((r) => r.url === '/api/cities');
    await search('Outro');
    expect(first.cancelled).toBe(true);
    http.expectOne((r) => r.url === '/api/cities').flush([]);
    await settle();
    expect(text()).toContain('Nenhuma cidade encontrada para "Outro".');
  });
});
