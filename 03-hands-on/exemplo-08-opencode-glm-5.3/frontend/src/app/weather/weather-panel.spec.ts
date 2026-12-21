import { HttpErrorResponse } from '@angular/common/http';
import { provideHttpClient, withFetch } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { WeatherPanel } from './weather-panel';

const CITY = {
  id: 3448744,
  name: 'São José',
  admin2: 'São José',
  admin1: 'Santa Catarina',
  country: 'Brasil',
  latitude: -27.61528,
  longitude: -48.6275,
};

const WEATHER = {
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

function search(fixture: ReturnType<typeof TestBed.createComponent<WeatherPanel>>) {
  return (name: string) => {
    const input = fixture.nativeElement.querySelector('input[type="search"]');
    input.value = name;
    input.dispatchEvent(new Event('input'));
    const form = fixture.nativeElement.querySelector('form');
    form.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  };
}

describe('WeatherPanel', () => {
  let fixture: ReturnType<typeof TestBed.createComponent<WeatherPanel>>;
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WeatherPanel],
      providers: [provideHttpClient(withFetch()), provideHttpClientTesting()],
    });

    fixture = TestBed.createComponent(WeatherPanel);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  it('campo com menos de 2 caracteres não faz requisição e mostra erro inline', () => {
    fixture.detectChanges();

    search(fixture)('a');

    httpTesting.expectNone((r) => r.url === '/api/cities');
    const error = fixture.nativeElement.querySelector('#city-input-error');
    expect(error?.textContent).toContain('Digite ao menos 2 caracteres.');
  });

  it('busca com 1 resultado carrega o clima direto, sem lista de cidades', () => {
    fixture.detectChanges();
    const submit = search(fixture);

    submit('Reykjavik');
    httpTesting
      .expectOne((r) => r.url === '/api/cities')
      .flush([CITY]);
    fixture.detectChanges();

    httpTesting.expectOne((r) => r.url === '/api/weather').flush(WEATHER);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('app-city-result-list')).toBeNull();
    const card = fixture.nativeElement.querySelector('app-weather-card');
    expect(card).not.toBeNull();
    expect(card!.textContent).toContain('São José');
    expect(card!.textContent).toContain('23°C');
  });

  it('busca com vários resultados mostra a lista e carrega clima da cidade escolhida', () => {
    fixture.detectChanges();
    const submit = search(fixture);

    submit('São José');
    httpTesting
      .expectOne((r) => r.url === '/api/cities')
      .flush([CITY, { ...CITY, id: 2, admin2: 'Braço do Norte' }]);
    fixture.detectChanges();

    const list = fixture.nativeElement.querySelector('app-city-result-list');
    expect(list).not.toBeNull();
    httpTesting.expectNone((r) => r.url === '/api/weather');

    const buttons = list!.querySelectorAll('button');
    buttons[1].click();
    fixture.detectChanges();

    const weatherReq = httpTesting.expectOne((r) => r.url === '/api/weather');
    expect(weatherReq.request.params.get('latitude')).toBe(String(CITY.latitude));
    weatherReq.flush(WEATHER);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('app-weather-card')).not.toBeNull();
  });

  it('busca sem resultados mostra mensagem de vazio, sem painel de erro', () => {
    fixture.detectChanges();
    const submit = search(fixture);

    submit('Xyzwq');
    httpTesting.expectOne((r) => r.url === '/api/cities').flush([]);
    fixture.detectChanges();

    const text = fixture.nativeElement.textContent;
    expect(text).toContain('Nenhuma cidade encontrada para "Xyzwq".');
    expect(fixture.nativeElement.querySelector('app-weather-error')).toBeNull();
  });

  it('erro 502 mostra WeatherError e "Tentar novamente" repete a requisição', () => {
    fixture.detectChanges();
    const submit = search(fixture);

    submit('Curitiba');
    httpTesting
      .expectOne((r) => r.url === '/api/cities')
      .flush(new ErrorEvent('network error'), {
        status: 502,
        statusText: 'Bad Gateway',
      });
    fixture.detectChanges();

    const errorPanel = fixture.nativeElement.querySelector('app-weather-error');
    expect(errorPanel).not.toBeNull();
    expect(errorPanel!.textContent).toContain(
      'Serviço de clima indisponível. Tente novamente em instantes.'
    );

    errorPanel!.querySelector('button')!.click();
    fixture.detectChanges();

    const retryReq = httpTesting.expectOne((r) => r.url === '/api/cities');
    expect(retryReq.request.params.get('name')).toBe('Curitiba');
    retryReq.flush([]);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Nenhuma cidade encontrada');
  });
});
