import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { Subscription } from 'rxjs';
import { CityResultList } from './city-result-list';
import { CitySearch } from './city-search';
import { WeatherApi } from './weather-api';
import { WeatherCard } from './weather-card';
import { WeatherError } from './weather-error';
import { WeatherSkeleton } from './weather-skeleton';
import { City, Weather } from './weather.models';

type View =
  | { kind: 'idle' }
  | { kind: 'choosing'; cities: City[] }
  | { kind: 'empty'; query: string }
  | { kind: 'loading' }
  | { kind: 'success'; weather: Weather; city: City | null; latitude: number; longitude: number }
  | { kind: 'error'; message: string };

@Component({
  selector: 'app-weather-panel',
  imports: [CitySearch, CityResultList, WeatherCard, WeatherError, WeatherSkeleton],
  templateUrl: './weather-panel.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherPanel {
  private readonly api = inject(WeatherApi);
  private sub?: Subscription;
  private token = 0;
  private retry: (() => void) | null = null;

  protected readonly view = signal<View>({ kind: 'idle' });
  protected readonly searching = signal(false);
  protected readonly locating = signal(false);
  protected readonly geoMessage = signal('');

  protected search(name: string): void {
    this.cancel();
    this.searching.set(true);
    this.sub = this.api.searchCities(name).subscribe({
      next: (cities) => {
        this.searching.set(false);
        if (cities.length === 0) this.view.set({ kind: 'empty', query: name });
        else if (cities.length === 1) this.loadWeather(cities[0]);
        else this.view.set({ kind: 'choosing', cities });
      },
      error: (e) => this.fail(e, () => this.search(name)),
    });
  }

  protected loadWeather(city: City): void {
    this.load(city, city.latitude, city.longitude);
  }

  protected locate(): void {
    this.cancel();
    this.geoMessage.set('');
    // Só no clique (navegador): evita acesso a navigator no SSR/prerender.
    if (!('geolocation' in navigator)) {
      this.geoMessage.set('Não foi possível obter sua localização.');
      return;
    }
    const token = this.token;
    this.locating.set(true);
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        if (token !== this.token) return;
        this.locating.set(false);
        this.load(null, pos.coords.latitude, pos.coords.longitude);
      },
      (err) => {
        if (token !== this.token) return;
        this.locating.set(false);
        this.geoMessage.set(
          err.code === 1
            ? 'Permissão de localização negada. Busque pelo nome da cidade.'
            : 'Não foi possível obter sua localização.',
        );
      },
      { enableHighAccuracy: false, timeout: 10000, maximumAge: 600000 },
    );
  }

  protected retryLast(): void {
    this.retry?.();
  }

  private load(city: City | null, latitude: number, longitude: number): void {
    this.cancel();
    this.view.set({ kind: 'loading' });
    this.sub = this.api.getWeather(latitude, longitude).subscribe({
      next: (weather) => this.view.set({ kind: 'success', weather, city, latitude, longitude }),
      error: (e) => this.fail(e, () => this.load(city, latitude, longitude)),
    });
  }

  private cancel(): void {
    this.sub?.unsubscribe();
    this.token++;
    this.searching.set(false);
    this.locating.set(false);
  }

  private fail(e: unknown, retry: () => void): void {
    this.searching.set(false);
    this.retry = retry;
    const status = e instanceof HttpErrorResponse ? e.status : 0;
    let message: string;
    if (status === 0) message = 'Não foi possível conectar ao servidor.';
    else if (status === 504) message = 'O serviço de clima demorou para responder. Tente novamente.';
    else if (status === 400 && typeof (e as HttpErrorResponse).error?.detail === 'string')
      message = (e as HttpErrorResponse).error.detail;
    else message = 'Serviço de clima indisponível. Tente novamente em instantes.';
    this.view.set({ kind: 'error', message });
  }
}
