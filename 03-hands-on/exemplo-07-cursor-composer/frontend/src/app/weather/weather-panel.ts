import { HttpErrorResponse } from '@angular/common/http';
import {
  ChangeDetectionStrategy,
  Component,
  inject,
  signal,
} from '@angular/core';
import { Subscription } from 'rxjs';

import { CitySearch } from './city-search';
import { CityResultList } from './city-result-list';
import { WeatherApi } from './weather-api';
import { City, ProblemDetail, Weather } from './weather.models';
import { WeatherCard } from './weather-card';
import { WeatherError } from './weather-error';
import { WeatherSkeleton } from './weather-skeleton';

type PanelPhase =
  | 'idle'
  | 'searching'
  | 'choosing'
  | 'empty'
  | 'loading'
  | 'success'
  | 'error';

type RetryAction =
  | { type: 'cities'; name: string }
  | { type: 'weather'; latitude: number; longitude: number; city: City | null; device: boolean };

@Component({
  selector: 'app-weather-panel',
  imports: [CitySearch, CityResultList, WeatherCard, WeatherError, WeatherSkeleton],
  templateUrl: './weather-panel.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherPanel {
  private readonly weatherApi = inject(WeatherApi);

  protected readonly phase = signal<PanelPhase>('idle');
  protected readonly locating = signal(false);
  protected readonly inlineMessage = signal<string | null>(null);
  protected readonly cities = signal<City[]>([]);
  protected readonly emptyQuery = signal('');
  protected readonly weather = signal<Weather | null>(null);
  protected readonly selectedCity = signal<City | null>(null);
  protected readonly usingDeviceLocation = signal(false);
  protected readonly deviceLatitude = signal<number | null>(null);
  protected readonly deviceLongitude = signal<number | null>(null);
  protected readonly errorMessage = signal('');

  private requestSeq = 0;
  private activeSubscription?: Subscription;
  private lastRetry?: RetryAction;

  protected onSearchSubmitted(name: string): void {
    this.inlineMessage.set(null);
    this.phase.set('searching');
    this.lastRetry = { type: 'cities', name };
    const seq = ++this.requestSeq;
    this.runRequest(
      this.weatherApi.searchCities(name).subscribe({
        next: (result) => {
          if (seq !== this.requestSeq) {
            return;
          }
          if (result.length === 0) {
            this.emptyQuery.set(name);
            this.phase.set('empty');
            return;
          }
          if (result.length === 1) {
            this.loadWeather(result[0].latitude, result[0].longitude, result[0], false, seq);
            return;
          }
          this.cities.set(result);
          this.phase.set('choosing');
        },
        error: (error) => this.handleHttpError(error, seq, 'searching'),
      }),
    );
  }

  protected onCitySelected(city: City): void {
    this.loadWeather(city.latitude, city.longitude, city, false, ++this.requestSeq);
  }

  protected onLocateRequested(): void {
    this.inlineMessage.set(null);
    if (typeof navigator === 'undefined' || !('geolocation' in navigator)) {
      this.inlineMessage.set('Não foi possível obter sua localização.');
      return;
    }
    this.locating.set(true);
    navigator.geolocation.getCurrentPosition(
      (position) => {
        this.locating.set(false);
        const { latitude, longitude } = position.coords;
        this.loadWeather(latitude, longitude, null, true, ++this.requestSeq);
      },
      (error) => {
        this.locating.set(false);
        if (error.code === error.PERMISSION_DENIED) {
          this.inlineMessage.set(
            'Permissão de localização negada. Busque pelo nome da cidade.',
          );
          return;
        }
        this.inlineMessage.set('Não foi possível obter sua localização.');
      },
      { enableHighAccuracy: false, timeout: 10000, maximumAge: 600000 },
    );
  }

  protected onRetry(): void {
    if (!this.lastRetry) {
      return;
    }
    const action = this.lastRetry;
    if (action.type === 'cities') {
      this.onSearchSubmitted(action.name);
      return;
    }
    this.loadWeather(
      action.latitude,
      action.longitude,
      action.city,
      action.device,
      ++this.requestSeq,
    );
  }

  private loadWeather(
    latitude: number,
    longitude: number,
    city: City | null,
    device: boolean,
    seq: number,
  ): void {
    this.phase.set('loading');
    this.usingDeviceLocation.set(device);
    this.selectedCity.set(city);
    this.deviceLatitude.set(device ? latitude : null);
    this.deviceLongitude.set(device ? longitude : null);
    this.lastRetry = { type: 'weather', latitude, longitude, city, device };
    this.runRequest(
      this.weatherApi.getWeather(latitude, longitude).subscribe({
        next: (data) => {
          if (seq !== this.requestSeq) {
            return;
          }
          this.weather.set(data);
          this.phase.set('success');
        },
        error: (error) => this.handleHttpError(error, seq, 'loading'),
      }),
    );
  }

  private handleHttpError(error: unknown, seq: number, _revertPhase: PanelPhase): void {
    if (seq !== this.requestSeq) {
      return;
    }
    this.errorMessage.set(this.mapErrorMessage(error));
    this.phase.set('error');
  }

  private mapErrorMessage(error: unknown): string {
    if (!(error instanceof HttpErrorResponse)) {
      return 'Não foi possível conectar ao servidor.';
    }
    if (error.status === 0) {
      return 'Não foi possível conectar ao servidor.';
    }
    if (error.status === 502) {
      return 'Serviço de clima indisponível. Tente novamente em instantes.';
    }
    if (error.status === 504) {
      return 'O serviço de clima demorou para responder. Tente novamente.';
    }
    const detail = (error.error as ProblemDetail | null)?.detail;
    if (error.status === 400 && detail) {
      return detail;
    }
    return 'Não foi possível conectar ao servidor.';
  }

  private runRequest(subscription: Subscription): void {
    this.activeSubscription?.unsubscribe();
    this.activeSubscription = subscription;
  }
}