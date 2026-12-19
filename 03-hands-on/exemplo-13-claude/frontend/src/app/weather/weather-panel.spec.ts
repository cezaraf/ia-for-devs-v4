import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  TestRequest,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { WeatherPanel } from './weather-panel';
import { City, Weather } from './weather.models';

describe('WeatherPanel', () => {
  it('SCN-021 painel inicial: h1 Clima, mensagem inicial, aria-live polite e nenhuma requisição', async () => {
    TestBed.configureTestingModule({
      imports: [WeatherPanel],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(WeatherPanel);
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('h1')?.textContent?.trim()).toBe('Clima');
    const region = el.querySelector('[aria-live]');
    expect(region?.getAttribute('aria-live')).toBe('polite');
    expect(region?.textContent).toContain('Digite uma cidade para ver o clima agora.');
    TestBed.inject(HttpTestingController).verify();
  });
});

describe('WeatherPanel busca e escolha de cidade (task_05)', () => {
  const sj1: City = {
    id: 1,
    name: 'São José',
    admin2: 'São José',
    admin1: 'Santa Catarina',
    country: 'Brasil',
    latitude: -27.61,
    longitude: -48.63,
  };
  const sj2: City = {
    id: 2,
    name: 'São José',
    admin2: 'Braço do Norte',
    admin1: 'Santa Catarina',
    country: 'Brasil',
    latitude: -28.21344,
    longitude: -49.16383,
  };
  let fixture: ComponentFixture<WeatherPanel>;
  let http: HttpTestingController;
  let el: HTMLElement;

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

  const input = () => el.querySelector('input') as HTMLInputElement;
  const buscar = () => el.querySelector('button[type=submit]') as HTMLButtonElement;
  const options = () =>
    Array.from(el.querySelectorAll('app-city-result-list button')) as HTMLButtonElement[];
  const settle = () => fixture.whenStable();
  const type = async (v: string) => {
    input().value = v;
    input().dispatchEvent(new Event('input'));
  };
  const search = async (v: string) => {
    await type(v);
    buscar().click();
    await settle();
  };
  const cities = (name: string) =>
    http.expectOne((r) => r.url === '/api/cities' && r.params.get('name') === name);
  const flush = async (req: TestRequest, body: City[]) => {
    req.flush(body);
    await settle();
  };

  it.each([[''], ['   '], ['a'], [' a ']])(
    'SCN-027 termo inválido "%s" não gera requisição',
    async (v) => {
      await search(v);
      expect(el.textContent).toContain('Digite ao menos 2 caracteres.');
      expect(input().getAttribute('aria-invalid')).toBe('true');
      const id = input().getAttribute('aria-describedby')!;
      expect(el.querySelector('#' + id)?.textContent).toContain('Digite ao menos 2 caracteres.');
      http.verify();
    },
  );

  it('SCN-028 Enter no campo envia o termo aparado', async () => {
    await type('  Curitiba  ');
    el.querySelector('form')!.dispatchEvent(new Event('submit'));
    await settle();
    cities('Curitiba');
  });

  it('SCN-029 uma cidade carrega o clima direto', async () => {
    await search('Reykjavik');
    const c = { ...sj1, id: 9, name: 'Reiquiavique', latitude: 64.13548, longitude: -21.89541 };
    await flush(cities('Reykjavik'), [c]);
    const w = http.expectOne((r) => r.url === '/api/weather');
    expect(w.request.params.get('latitude')).toBe('64.13548');
    expect(w.request.params.get('longitude')).toBe('-21.89541');
    expect(options().length).toBe(0);
  });

  it('SCN-030 homônimos exibem a lista sem carregar o clima', async () => {
    await search('São José');
    await flush(cities('São José'), [sj1, sj2]);
    expect(options().map((b) => b.querySelectorAll('span')[1].textContent?.trim())).toEqual([
      'Santa Catarina, Brasil',
      'Braço do Norte — Santa Catarina, Brasil',
    ]);
    http.expectNone('/api/weather');
  });

  it('SCN-031 escolha na lista carrega o clima da opção escolhida', async () => {
    await search('São José');
    await flush(cities('São José'), [sj1, sj2]);
    options()[1].click();
    const w = http.expectOne((r) => r.url === '/api/weather');
    expect(w.request.params.get('latitude')).toBe('-28.21344');
    expect(w.request.params.get('longitude')).toBe('-49.16383');
  });

  it('SCN-032 nenhuma cidade encontrada', async () => {
    await search('Xyzwq');
    await flush(cities('Xyzwq'), []);
    expect(el.textContent).toContain('Nenhuma cidade encontrada para "Xyzwq".');
    expect(el.textContent).toContain('Tente "Cidade, UF" ou "Cidade, País".');
    expect(el.querySelector('[role=alert]')).toBeNull();
  });

  it.each([
    ['São José', 'Santa Catarina', 'Santa Catarina, Brasil', 'São José', 'Brasil'],
    [
      'São José',
      'Santa Catarina',
      'Braço do Norte — Santa Catarina, Brasil',
      'Braço do Norte',
      'Brasil',
    ],
    ['São José', 'Saint Joseph', 'Saint Joseph, Dominica', null, 'Dominica'],
    ['Vila', null, 'Brasil', null, 'Brasil'],
    ['Vila', null, 'Centro', 'Centro', null],
  ])(
    'SCN-033 linha 2 do candidato %s / %s -> %s',
    async (name, admin1, linha2, admin2, country) => {
      await search('Vila');
      const a: City = { id: 1, name, admin2, admin1, country, latitude: 1, longitude: 1 };
      await flush(cities('Vila'), [a, { ...a, id: 2 }]);
      expect(options()[0].querySelectorAll('span')[1].textContent?.trim()).toBe(linha2);
    },
  );

  it('SCN-034 botão "Buscar" ocupado durante a busca, conteúdo mantido', async () => {
    await search('São José');
    await flush(cities('São José'), [sj1, sj2]);
    await search('Curitiba');
    expect(buscar().disabled).toBe(true);
    expect(buscar().getAttribute('aria-busy')).toBe('true');
    expect(options().length).toBe(2);
    cities('Curitiba');
  });

  it('SCN-035 busca mais recente vence', async () => {
    await search('Curitiba');
    const first = cities('Curitiba');
    await type('São José');
    el.querySelector('form')!.dispatchEvent(new Event('submit')); // botão desabilitado: submit direto
    await settle();
    expect(first.cancelled).toBe(true);
    const second = cities('São José');
    expect(second.cancelled).toBe(false);
    expect(buscar().disabled).toBe(true);
    expect(buscar().getAttribute('aria-busy')).toBe('true');
    await flush(second, [sj1, sj2]);
    expect(options().length).toBe(2);
    expect(buscar().disabled).toBe(false);
  });

  it('SCN-052 escolha durante busca pendente libera o botão "Buscar"', async () => {
    await search('São José');
    await flush(cities('São José'), [sj1, sj2]);
    await search('Curitiba');
    const pend = cities('Curitiba');
    options()[1].click();
    await settle();
    expect(pend.cancelled).toBe(true);
    const w = http.expectOne((r) => r.url === '/api/weather');
    expect(w.request.params.get('latitude')).toBe('-28.21344');
    expect(buscar().disabled).toBe(false);
    expect(buscar().getAttribute('aria-busy')).not.toBe('true');
  });
});

describe('WeatherPanel exibição do clima (task_06)', () => {
  const curitiba: City = {
    id: 3,
    name: 'Curitiba',
    admin2: null,
    admin1: 'Paraná',
    country: 'Brasil',
    latitude: -25.43,
    longitude: -49.27,
  };
  const base: Weather = {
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
  let fixture: ComponentFixture<WeatherPanel>;
  let http: HttpTestingController;
  let el: HTMLElement;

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

  // busca "Curitiba" (1 resultado) e devolve a requisição de clima pendente
  const load = async () => {
    const input = el.querySelector('input') as HTMLInputElement;
    input.value = 'Curitiba';
    input.dispatchEvent(new Event('input'));
    (el.querySelector('button[type=submit]') as HTMLButtonElement).click();
    await fixture.whenStable();
    http.expectOne((r) => r.url === '/api/cities').flush([curitiba]);
    await fixture.whenStable();
    return http.expectOne((r) => r.url === '/api/weather');
  };
  const show = async (w: Partial<Weather>, c: City = curitiba) => {
    curitiba.admin1 = c.admin1;
    const req = await load();
    req.flush({ ...base, ...w });
    await fixture.whenStable();
  };

  it('SCN-036 placeholder durante o carregamento do clima', async () => {
    await load();
    const sk = el.querySelector('app-weather-skeleton [aria-busy]');
    expect(sk?.getAttribute('aria-busy')).toBe('true');
    expect(sk?.textContent).toContain('Carregando clima');
    expect(el.querySelector('app-weather-card')).toBeNull();
  });

  it('SCN-037 cartão de clima completo', async () => {
    await show({});
    const t = el.querySelector('app-weather-card')!.textContent!.replace(/\s+/g, ' ');
    for (const s of [
      'Curitiba',
      'Paraná, Brasil',
      'rainy',
      '23°C',
      'Chuva fraca',
      'Sensação térmica24°C',
      'Umidade65%',
      'Vento12 km/h NE',
      'Atualizado às 14:30 (horário local)',
      'Dados: Open-Meteo.com (CC BY 4.0)',
    ])
      expect(t).toContain(s);
    expect(el.querySelector('app-weather-skeleton')).toBeNull();
    el.querySelectorAll('.material-symbols-sharp').forEach((i) =>
      expect(i.getAttribute('aria-hidden')).toBe('true'),
    );
  });

  it('SCN-037 subtítulo só com o país quando admin1 é nulo', async () => {
    await show({}, { ...curitiba, admin1: null });
    const sub = el.querySelector('app-weather-card header p')!.textContent!.trim();
    expect(sub).toBe('Brasil');
  });

  for (const [temperatura, exibido] of [
    [23.5, '24°C'],
    [-2.6, '-3°C'],
    [-0.4, '0°C'],
  ] as const) {
    it(`SCN-038 temperatura ${temperatura} exibida como ${exibido}`, async () => {
      await show({ temperature: temperatura });
      expect(el.querySelector('app-weather-card .text-temp')?.textContent?.trim()).toBe(exibido);
    });
  }
});

describe('WeatherPanel falhas e Tentar novamente (task_07)', () => {
  const c: City = {
    id: 1,
    name: 'Curitiba',
    admin2: 'Curitiba',
    admin1: 'Paraná',
    country: 'Brasil',
    latitude: -25.42778,
    longitude: -49.27306,
  };
  let fixture: ComponentFixture<WeatherPanel>;
  let http: HttpTestingController;
  let el: HTMLElement;
  const problem = (status: number, detail = 'x') => ({
    type: 'about:blank',
    title: 't',
    status,
    detail,
    instance: '/api',
  });
  const text = () => el.querySelector('app-weather-error')?.textContent?.replace(/\s+/g, ' ');
  const retryBtn = () => el.querySelector('app-weather-error button') as HTMLButtonElement;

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

  const buscar = async () => {
    const i = el.querySelector('input') as HTMLInputElement;
    i.value = 'Curitiba';
    i.dispatchEvent(new Event('input'));
    (el.querySelector('button[type=submit]') as HTMLButtonElement).click();
    await fixture.whenStable();
    return http.expectOne((r) => r.url === '/api/cities');
  };
  const cidadeFalha = async (
    body: object | string,
    opts: { status: number; statusText: string },
  ) => {
    (await buscar()).flush(body, opts);
    await fixture.whenStable();
  };
  const clima = async () => {
    (await buscar()).flush([c]);
    await fixture.whenStable();
    return http.expectOne((r) => r.url === '/api/weather');
  };

  it('SCN-041 502 exibe componente de erro completo', async () => {
    await cidadeFalha(problem(502), { status: 502, statusText: 'Bad Gateway' });
    const alert = el.querySelector('[role=alert]')!;
    expect(alert.querySelector('h2')?.textContent).toBe('Erro');
    expect(text()).toContain('Serviço de clima indisponível. Tente novamente em instantes.');
    expect(retryBtn().textContent).toContain('Tentar novamente');
  });

  it('SCN-042 504 exibe mensagem de timeout', async () => {
    (await clima()).flush(problem(504), { status: 504, statusText: 'Gateway Timeout' });
    await fixture.whenStable();
    expect(text()).toContain('O serviço de clima demorou para responder. Tente novamente.');
    expect(retryBtn()).toBeTruthy();
  });

  it('SCN-043 status 0 sem resposta exibe mensagem de conexão', async () => {
    (await buscar()).error(new ProgressEvent('error'), { status: 0, statusText: '' });
    await fixture.whenStable();
    expect(text()).toContain('Não foi possível conectar ao servidor.');
    expect(retryBtn()).toBeTruthy();
  });

  it('SCN-043 status 500 text/plain com corpo vazio exibe mensagem de conexão', async () => {
    await cidadeFalha('', { status: 500, statusText: 'Internal Server Error' });
    expect(text()).toContain('Não foi possível conectar ao servidor.');
    expect(retryBtn()).toBeTruthy();
  });

  it('SCN-044 400 inesperado exibe o detail do backend', async () => {
    const d = "O parâmetro 'name' deve ter entre 2 e 100 caracteres.";
    await cidadeFalha(problem(400, d), { status: 400, statusText: 'Bad Request' });
    expect(text()).toContain(d);
    expect(retryBtn()).toBeTruthy();
  });

  it('SCN-045 Tentar novamente repete GET /api/cities?name=Curitiba', async () => {
    await cidadeFalha(problem(502), { status: 502, statusText: 'Bad Gateway' });
    http.verify();
    retryBtn().click();
    await fixture.whenStable();
    const r = http.expectOne((q) => q.url === '/api/cities');
    expect(r.request.params.get('name')).toBe('Curitiba');
    http.verify();
  });

  it('SCN-045 Tentar novamente repete GET /api/weather com as mesmas coordenadas', async () => {
    (await clima()).flush(problem(502), { status: 502, statusText: 'Bad Gateway' });
    await fixture.whenStable();
    http.verify();
    retryBtn().click();
    await fixture.whenStable();
    const r = http.expectOne((q) => q.url === '/api/weather');
    expect(r.request.params.get('latitude')).toBe('-25.42778');
    expect(r.request.params.get('longitude')).toBe('-49.27306');
    http.verify();
  });
});

describe('WeatherPanel localização atual (task_08)', () => {
  let fixture: ComponentFixture<WeatherPanel>;
  let http: HttpTestingController;
  let el: HTMLElement;
  let ok: PositionCallback;
  let fail: PositionErrorCallback;
  let opts: PositionOptions | undefined;
  const geoStub = {
    getCurrentPosition: (s: PositionCallback, e: PositionErrorCallback, o?: PositionOptions) => {
      ok = s;
      fail = e;
      opts = o;
    },
  };
  const pos = (latitude: number, longitude: number) =>
    ({ coords: { latitude, longitude } }) as GeolocationPosition;
  const err = (code: number) =>
    ({
      code,
      PERMISSION_DENIED: 1,
      POSITION_UNAVAILABLE: 2,
      TIMEOUT: 3,
    }) as GeolocationPositionError;
  const locBtn = () =>
    [...el.querySelectorAll('button')].find(
      (b) => b.textContent!.includes('Localizando') || b.textContent!.includes('localização'),
    ) as HTMLButtonElement;
  const clickLoc = async () => {
    locBtn().click();
    await fixture.whenStable();
  };
  const settle = async (f: () => void) => {
    f();
    await fixture.whenStable();
  };
  const flat = () => el.textContent!.replace(/\s+/g, ' ');

  const setGeo = (g: unknown) =>
    Object.defineProperty(navigator, 'geolocation', { value: g, configurable: true });

  beforeEach(async () => {
    setGeo(geoStub);
    TestBed.configureTestingModule({
      imports: [WeatherPanel],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(WeatherPanel);
    http = TestBed.inject(HttpTestingController);
    el = fixture.nativeElement;
    await fixture.whenStable();
  });

  afterEach(() => {
    delete (navigator as unknown as Record<string, unknown>)['geolocation'];
  });

  it('SCN-046 permissão concedida consulta /api/weather e exibe Sua localização', async () => {
    await clickLoc();
    await settle(() => ok(pos(-27.6153, -48.6318)));
    const r = http.expectOne((q) => q.url === '/api/weather');
    expect(r.request.params.get('latitude')).toBe('-27.6153');
    expect(r.request.params.get('longitude')).toBe('-48.6318');
    r.flush({
      observedAt: '2026-12-18T10:00',
      temperature: 25,
      apparentTemperature: 26,
      relativeHumidity: 60,
      windSpeed: 10,
      windDirectionCardinal: 'N',
      weatherCode: 0,
      description: 'Céu limpo',
      icon: 'sunny',
    });
    await fixture.whenStable();
    expect(flat()).toContain('Sua localização');
    expect(flat()).toContain('-27.62, -48.63');
  });

  it('SCN-047 botão indica Localizando… e usa as opções fixas', async () => {
    await clickLoc();
    expect(locBtn().disabled).toBe(true);
    expect(locBtn().textContent).toContain('Localizando…');
    expect(opts).toEqual({ enableHighAccuracy: false, timeout: 10000, maximumAge: 600000 });
  });

  it('SCN-048 permissão negada mostra texto secundário sem alert e some ao buscar', async () => {
    await clickLoc();
    await settle(() => fail(err(1)));
    const msg = 'Permissão de localização negada. Busque pelo nome da cidade.';
    expect(flat()).toContain(msg);
    expect(el.querySelector('[role=alert]')).toBeNull();
    expect(el.querySelector('p.text-text-muted')?.textContent).toContain(msg);
    expect((el.querySelector('input') as HTMLInputElement).disabled).toBe(false);
    expect((el.querySelector('button[type=submit]') as HTMLButtonElement).disabled).toBe(false);
    const i = el.querySelector('input') as HTMLInputElement;
    i.value = 'Curitiba';
    i.dispatchEvent(new Event('input'));
    (el.querySelector('button[type=submit]') as HTMLButtonElement).click();
    await fixture.whenStable();
    expect(flat()).not.toContain(msg);
    http.expectOne((q) => q.url === '/api/cities');
  });

  for (const [nome, act] of [
    ['posição indisponível', () => fail(err(2))],
    ['tempo esgotado', () => fail(err(3))],
  ] as const) {
    it(`SCN-049 ${nome} mostra mensagem e não chama /api/weather`, async () => {
      await clickLoc();
      await settle(act);
      expect(flat()).toContain('Não foi possível obter sua localização.');
      expect(locBtn().disabled).toBe(false);
      http.expectNone((q) => q.url === '/api/weather');
    });
  }

  it('SCN-049 navegador sem suporte mostra mensagem e não chama /api/weather', async () => {
    setGeo(undefined);
    delete (navigator as unknown as Record<string, unknown>)['geolocation'];
    await clickLoc();
    expect(flat()).toContain('Não foi possível obter sua localização.');
    http.expectNone((q) => q.url === '/api/weather');
  });

  it('SCN-050 posição tardia após uma busca é descartada e o botão é reabilitado', async () => {
    await clickLoc();
    const i = el.querySelector('input') as HTMLInputElement;
    i.value = 'Curitiba';
    i.dispatchEvent(new Event('input'));
    (el.querySelector('button[type=submit]') as HTMLButtonElement).click();
    await fixture.whenStable();
    await settle(() => ok(pos(-27.6153, -48.6318)));
    http.expectNone((q) => q.url === '/api/weather');
    expect(locBtn().disabled).toBe(false);
    expect(locBtn().textContent).toContain('Usar minha localização');
  });

  it('BUG-001 localização negada durante clima pendente não deixa o skeleton preso', async () => {
    const i = el.querySelector('input') as HTMLInputElement;
    i.value = 'Curitiba';
    i.dispatchEvent(new Event('input'));
    (el.querySelector('button[type=submit]') as HTMLButtonElement).click();
    await fixture.whenStable();
    http
      .expectOne((q) => q.url === '/api/cities')
      .flush([
        {
          id: 1,
          name: 'Curitiba',
          admin1: 'Paraná',
          country: 'Brasil',
          latitude: -25.4,
          longitude: -49.2,
        },
      ]);
    await fixture.whenStable();
    expect(el.querySelector('app-weather-skeleton')).not.toBeNull();
    await clickLoc();
    await settle(() => fail(err(1)));
    expect(el.querySelector('app-weather-skeleton')).toBeNull();
    expect(flat()).toContain('Permissão de localização negada.');
  });

  it('BUG-002 mensagem de localização fica dentro da região aria-live', async () => {
    await clickLoc();
    await settle(() => fail(err(2)));
    expect(el.querySelector('section[aria-live=polite]')?.textContent).toContain(
      'Não foi possível obter sua localização.',
    );
  });

  it('SCN-045 Tentar novamente repete o clima da localização com as mesmas coordenadas', async () => {
    await clickLoc();
    await settle(() => ok(pos(-27.6153, -48.6318)));
    http
      .expectOne((q) => q.url === '/api/weather')
      .flush({ status: 502, detail: 'x' }, { status: 502, statusText: 'Bad Gateway' });
    await fixture.whenStable();
    (el.querySelector('app-weather-error button') as HTMLButtonElement).click();
    await fixture.whenStable();
    const r = http.expectOne((q) => q.url === '/api/weather');
    expect(r.request.params.get('latitude')).toBe('-27.6153');
  });
});
