import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Subscription, finalize } from 'rxjs';
import { CityResultList } from './city-result-list';
import { CitySearch } from './city-search';
import { WeatherCard } from './weather-card';
import { WeatherError } from './weather-error';
import { WeatherSkeleton } from './weather-skeleton';
import { WeatherApi } from './weather-api';
import { City, Weather } from './weather.models';

const GEO_UNAVAILABLE = 'Não foi possível obter sua localização.';
const GEO_DENIED = 'Permissão de localização negada. Busque pelo nome da cidade.';

@Component({
  selector: 'app-weather-panel',
  imports: [CitySearch, CityResultList, WeatherCard, WeatherError, WeatherSkeleton],
  templateUrl: './weather-panel.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherPanel {
  private readonly api = inject(WeatherApi);

  protected readonly view = signal<'idle' | 'choosing' | 'empty' | 'loading' | 'success' | 'error'>(
    'idle',
  );
  protected readonly searching = signal(false);
  protected readonly locating = signal(false);
  protected readonly cities = signal<City[]>([]);
  protected readonly weather = signal<Weather | null>(null);
  protected readonly city = signal<City | null>(null);
  protected readonly coords = signal({ latitude: 0, longitude: 0 });
  protected readonly query = signal('');
  protected readonly geoMessage = signal('');

  protected readonly errorMessage = signal('');

  private retry: (() => void) | null = null;
  private pending?: Subscription;
  private seq = 0;

  constructor() {
    inject(DestroyRef).onDestroy(() => this.pending?.unsubscribe());
  }

  protected onSearch(name: string): void {
    const seq = this.next();
    this.query.set(name);
    this.searching.set(true);
    this.pending = this.api
      .searchCities(name)
      .pipe(
        // roda também no unsubscribe(): só libera se esta busca ainda é a atual (ADR-004)
        finalize(() => {
          if (seq === this.seq) this.searching.set(false);
        }),
      )
      .subscribe({
        next: (cities) => {
          if (cities.length === 0) this.view.set('empty');
          else if (cities.length === 1) this.loadCity(cities[0]);
          else {
            this.cities.set(cities);
            this.view.set('choosing');
          }
        },
        error: (e) => this.fail(e, () => this.onSearch(name)),
      });
  }

  protected onSelect(city: City): void {
    this.next();
    this.searching.set(false);
    this.loadCity(city);
  }

  protected onLocate(): void {
    const seq = this.next();
    this.searching.set(false);
    // ponytail: navigator só aqui (handler de clique), nunca na inicialização (prerender)
    if (!('geolocation' in navigator)) {
      this.geoFail(GEO_UNAVAILABLE);
      return;
    }
    this.locating.set(true);
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        this.locating.set(false);
        if (seq !== this.seq) return;
        this.loadWeather(pos.coords.latitude, pos.coords.longitude, null);
      },
      (err) => {
        this.locating.set(false);
        if (seq !== this.seq) return;
        this.geoFail(err.code === err.PERMISSION_DENIED ? GEO_DENIED : GEO_UNAVAILABLE);
      },
      { enableHighAccuracy: false, timeout: 10000, maximumAge: 600000 },
    );
  }

  // onLocate cancelou um clima pendente: não deixar o skeleton preso (REVIEW-001)
  private geoFail(message: string): void {
    this.geoMessage.set(message);
    if (this.view() === 'loading') this.view.set('idle');
  }

  protected onRetry(): void {
    this.retry?.();
  }

  // "Tentar novamente" é ação nova: onSearch/onRetryWeather já cancelam o pendente e incrementam seq
  private onRetryWeather(lat: number, lon: number, city: City | null): void {
    this.next();
    this.loadWeather(lat, lon, city);
  }

  // ADR-003: classifica pelo corpo (ProblemDetail), não só pelo status
  private fail(e: unknown, retry: () => void): void {
    const body = e instanceof HttpErrorResponse ? e.error : null;
    const pd = typeof body?.status === 'number' ? body : null;
    this.errorMessage.set(
      !pd
        ? 'Não foi possível conectar ao servidor.'
        : pd.status === 504
          ? 'O serviço de clima demorou para responder. Tente novamente.'
          : pd.status === 400
            ? String(pd.detail ?? '')
            : 'Serviço de clima indisponível. Tente novamente em instantes.',
    );
    this.retry = retry;
    this.view.set('error');
  }

  private next(): number {
    this.pending?.unsubscribe();
    this.geoMessage.set('');
    return ++this.seq;
  }

  private loadCity(city: City): void {
    this.loadWeather(city.latitude, city.longitude, city);
  }

  private loadWeather(lat: number, lon: number, city: City | null): void {
    this.pending?.unsubscribe();
    this.city.set(city);
    this.coords.set({ latitude: lat, longitude: lon });
    this.view.set('loading');
    this.pending = this.api.getWeather(lat, lon).subscribe({
      next: (weather) => {
        this.weather.set(weather);
        this.view.set('success');
      },
      error: (e) => this.fail(e, () => this.onRetryWeather(lat, lon, city)),
    });
  }
}
