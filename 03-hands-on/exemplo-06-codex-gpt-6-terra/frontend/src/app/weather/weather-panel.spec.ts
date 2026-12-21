import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { WeatherPanel } from './weather-panel';

describe('WeatherPanel busca', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [WeatherPanel],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
  });

  it('impede o envio nativo e consulta cidades ao submeter o formulário', () => {
    const fixture = TestBed.createComponent(WeatherPanel);
    fixture.detectChanges();
    const input: HTMLInputElement = fixture.nativeElement.querySelector('input');
    input.value = 'Curitiba';
    input.dispatchEvent(new Event('input'));
    const form: HTMLFormElement = fixture.nativeElement.querySelector('form');
    const event = new Event('submit', { bubbles: true, cancelable: true });
    form.dispatchEvent(event);
    expect(event.defaultPrevented).toBe(true);
    const http = TestBed.inject(HttpTestingController);
    const request = http.expectOne((req) => req.url === '/api/cities' && req.params.get('name') === 'Curitiba');
    expect(request.request.method).toBe('GET');
    request.flush([]);
    http.verify();
  });
});
