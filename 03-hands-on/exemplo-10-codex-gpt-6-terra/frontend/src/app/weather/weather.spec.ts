import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { WeatherApi } from './weather-api';
import { WeatherPanel } from './weather-panel';
import { City } from './weather.models';
const city: City = { id: 1, name: 'Curitiba', admin2: null, admin1: 'Paraná', country: 'Brasil', latitude: -25, longitude: -49 };
describe('Weather', () => {
 let http: HttpTestingController;
 beforeEach(() => { TestBed.configureTestingModule({ imports: [WeatherPanel], providers: [provideHttpClient(), provideHttpClientTesting()] }); http = TestBed.inject(HttpTestingController); });
 afterEach(() => http.verify());
 it('envia parâmetros em URLs relativas', () => { const api = TestBed.inject(WeatherApi); api.cities('São José').subscribe(); const cities = http.expectOne(r => r.url === '/api/cities'); expect(cities.request.params.get('name')).toBe('São José'); cities.flush([]); api.weather(-25, -49).subscribe(); const weather = http.expectOne(r => r.url === '/api/weather'); expect(weather.request.params.get('latitude')).toBe('-25'); expect(weather.request.params.get('longitude')).toBe('-49'); weather.flush({}); });
 it('valida o campo sem requisição', async () => { const fixture = TestBed.createComponent(WeatherPanel); fixture.detectChanges(); await fixture.whenStable(); fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit')); fixture.detectChanges(); await fixture.whenStable(); expect(fixture.nativeElement.textContent).toContain('Digite ao menos 2 caracteres.'); http.expectNone('/api/cities'); });
 it('carrega cidade única diretamente', () => { const fixture = TestBed.createComponent(WeatherPanel); fixture.componentInstance.search('Curitiba'); http.expectOne(r => r.url === '/api/cities').flush([city]); expect(fixture.componentInstance.state()).toBe('loading'); const req = http.expectOne(r => r.url === '/api/weather'); expect(req.request.params.get('latitude')).toBe('-25'); req.flush({}); expect(fixture.componentInstance.state()).toBe('success'); });
 it('espera escolha para resultados ambíguos', () => { const fixture = TestBed.createComponent(WeatherPanel); fixture.componentInstance.search('Curitiba'); http.expectOne(r => r.url === '/api/cities').flush([city, { ...city, id: 2 }]); expect(fixture.componentInstance.state()).toBe('choosing'); http.expectNone(r => r.url === '/api/weather'); });
 it('mostra vazio e repete busca após erro', () => { const fixture = TestBed.createComponent(WeatherPanel); const panel = fixture.componentInstance; panel.search('Xyzwq'); http.expectOne(r => r.url === '/api/cities').flush([]); expect(panel.state()).toBe('empty'); panel.search('Paris'); http.expectOne(r => r.url === '/api/cities').flush({}, { status: 502, statusText: 'Bad Gateway' }); expect(panel.error()).toContain('Serviço de clima indisponível'); panel.retry(); const retry = http.expectOne(r => r.url === '/api/cities'); expect(retry.request.params.get('name')).toBe('Paris'); retry.flush([]); });
 it('cancela a busca anterior', () => { const fixture = TestBed.createComponent(WeatherPanel); const panel = fixture.componentInstance; panel.search('Paris'); const first = http.expectOne(r => r.url === '/api/cities'); panel.search('Curitiba'); expect(first.cancelled).toBe(true); http.expectOne(r => r.url === '/api/cities').flush([]); expect(panel.query()).toBe('Curitiba'); });
});
