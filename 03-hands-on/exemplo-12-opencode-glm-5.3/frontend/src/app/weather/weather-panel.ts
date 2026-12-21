import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { Observable, Subscription } from 'rxjs';

import { CitySearch } from './city-search';
import { CityResultList } from './city-result-list';
import { WeatherApi } from './weather-api';
import { WeatherCard } from './weather-card';
import { WeatherError } from './weather-error';
import { WeatherSkeleton } from './weather-skeleton';
import { City, Weather } from './weather.models';

type PanelState = 'idle' | 'searching' | 'choosing' | 'empty' | 'loading' | 'success' | 'error';
type ViewState = Exclude<PanelState, 'searching'>;

/**
 * Container da página: único componente que chama a `WeatherApi`, guarda o estado do painel,
 * orquestra geolocalização e o "tentar novamente" (repete a última requisição que falhou).
 */
@Component({
  selector: 'app-weather-panel',
  imports: [CitySearch, CityResultList, WeatherCard, WeatherError, WeatherSkeleton],
  templateUrl: './weather-panel.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherPanel {
  private readonly api = inject(WeatherApi);
  private subscription?: Subscription;
  private retryRequest?: () => void;

  protected readonly state = signal<PanelState>('idle');
  protected readonly view = signal<ViewState>('idle');
  protected readonly cities = signal<City[]>([]);
  protected readonly weather = signal<Weather | null>(null);
  protected readonly city = signal<City | null>(null);
  protected readonly latitude = signal<number | null>(null);
  protected readonly longitude = signal<number | null>(null);
  protected readonly errorMessage = signal('');
  protected readonly emptyQuery = signal('');
  protected readonly geoMessage = signal('');
  protected readonly locating = signal(false);

  protected onSearch(name: string): void {
    this.geoMessage.set('');
    this.state.set('searching');
    this.run(
      () => this.api.searchCities(name),
      (cities) => {
        if (cities.length === 0) {
          this.emptyQuery.set(name);
          this.setView('empty');
          return;
        }
        this.cities.set(cities);
        if (cities.length === 1) {
          this.loadWeather(cities[0]);
          return;
        }
        this.setView('choosing');
      },
      () => this.onSearch(name),
    );
  }

  protected onCitySelected(city: City): void {
    this.loadWeather(city);
  }

  protected onRetry(): void {
    this.retryRequest?.();
  }

  protected onLocate(): void {
    if (!('geolocation' in navigator)) {
      this.geoMessage.set('Não foi possível obter sua localização.');
      return;
    }
    this.geoMessage.set('');
    this.locating.set(true);
    navigator.geolocation.getCurrentPosition(
      (position) => {
        this.locating.set(false);
        this.loadWeather(null, position.coords.latitude, position.coords.longitude);
      },
      (error) => {
        this.locating.set(false);
        this.geoMessage.set(
          error.code === error.PERMISSION_DENIED
            ? 'Permissão de localização negada. Busque pelo nome da cidade.'
            : 'Não foi possível obter sua localização.',
        );
      },
      { enableHighAccuracy: false, timeout: 10000, maximumAge: 600000 },
    );
  }

  private loadWeather(city: City | null, latitude?: number, longitude?: number): void {
    const lat = city ? city.latitude : latitude!;
    const lon = city ? city.longitude : longitude!;
    this.city.set(city);
    this.latitude.set(city ? null : lat);
    this.longitude.set(city ? null : lon);
    this.setView('loading');
    this.run(
      () => this.api.getWeather(lat, lon),
      (weather) => {
        this.weather.set(weather);
        this.setView('success');
      },
      () => this.loadWeather(city, latitude, longitude),
    );
  }

  private run<T>(
    request: () => Observable<T>,
    onSuccess: (result: T) => void,
    retry: () => void,
  ): void {
    this.subscription?.unsubscribe();
    this.subscription = request().subscribe({
      next: onSuccess,
      error: (error: HttpErrorResponse) => {
        this.retryRequest = retry;
        this.errorMessage.set(this.messageFor(error));
        this.setView('error');
      },
    });
  }

  private setView(view: ViewState): void {
    this.view.set(view);
    this.state.set(view);
  }

  private messageFor(error: HttpErrorResponse): string {
    if (error.status === 502) {
      return 'Serviço de clima indisponível. Tente novamente em instantes.';
    }
    if (error.status === 504) {
      return 'O serviço de clima demorou para responder. Tente novamente.';
    }
    if (error.status === 400) {
      const detail = (error.error as { detail?: string } | null)?.detail;
      if (detail) {
        return detail;
      }
    }
    return 'Não foi possível conectar ao servidor.';
  }
}
