import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { WeatherData } from './weather/weather.service';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  afterEach(() => {
    TestBed.inject(HttpTestingController).verify();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render the weather panel', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Painel de Clima');
    expect(compiled.querySelector('input[aria-label="Nome da cidade"]')).toBeTruthy();
    expect(
      compiled.textContent,
    ).toContain('Nenhuma busca ainda — digite uma cidade ou use sua localização.');
  });

  it('should query the backend (not navigate) when the form is submitted', async () => {
    const http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;

    const input = compiled.querySelector<HTMLInputElement>('input[name="city"]')!;
    input.value = 'Goiânia';
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    compiled.querySelector('form')!.dispatchEvent(new Event('submit'));

    const req = http.expectOne(
      (r) => r.url === 'http://localhost:8083/api/weather',
      'esperava requisição ao backend',
    );
    expect(req.request.params.get('city')).toBe('Goiânia');

    const mock: WeatherData = {
      city: 'Goiânia',
      region: 'Goiás',
      country: 'Brasil',
      latitude: -16.68,
      longitude: -49.25,
      temperature: 28.4,
      apparentTemperature: 29.1,
      humidity: 55,
      precipitation: 0,
      windSpeed: 8.3,
      weatherCode: 2,
      description: 'Parcialmente nublado',
      isDay: true,
      observedAt: '2026-12-15T20:00',
    };
    req.flush(mock);
    await fixture.whenStable();
    fixture.detectChanges();

    expect(compiled.querySelector('h2')?.textContent).toContain('Goiânia');
    expect(compiled.textContent).toContain('28.4°C');
  });
});
