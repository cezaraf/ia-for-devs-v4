import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { WeatherApi } from './weather-api';
import { City, Weather } from './weather.models';
import { CityResultList } from './city-result-list';
import { CitySearch } from './city-search';
import { WeatherCard } from './weather-card';
import { WeatherError } from './weather-error';
import { WeatherSkeleton } from './weather-skeleton';

type PanelView = 'idle' | 'choosing' | 'empty' | 'loading' | 'success' | 'error';

const GEO_OPTIONS: PositionOptions = {
  enableHighAccuracy: false,
  timeout: 10000,
  maximumAge: 600000,
};

@Component({
  selector: 'app-weather-panel',
  imports: [CitySearch, CityResultList, WeatherCard, WeatherError, WeatherSkeleton],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './weather-panel.html',
})
export class WeatherPanel {
  private readonly api = inject(WeatherApi);

  protected readonly view = signal<PanelView>('idle');
  protected readonly searching = signal(false);
  protected readonly locating = signal(false);
  protected readonly cities = signal<City[]>([]);
  protected readonly weather = signal<Weather | null>(null);
  protected readonly placeName = signal('');
  protected readonly placeDetail = signal('');
  protected readonly errorMessage = signal('');
  protected readonly emptyQuery = signal('');
  protected readonly geoMessage = signal('');

  private requestId = 0;
  private lastFailedRequest: (() => void) | null = null;

  protected onSearchSubmitted(name: string): void {
    const id = ++this.requestId;
    this.searching.set(true);
    this.api.searchCities(name).subscribe({
      next: (cities) => {
        if (id !== this.requestId) {
          return;
        }
        this.searching.set(false);
        if (cities.length === 0) {
          this.emptyQuery.set(name);
          this.view.set('empty');
          return;
        }
        if (cities.length === 1) {
          this.loadWeather(id, cities[0]);
          return;
        }
        this.cities.set(cities);
        this.view.set('choosing');
      },
      error: (error: HttpErrorResponse) => {
        if (id !== this.requestId) {
          return;
        }
        this.searching.set(false);
        this.showError(error, () => this.onSearchSubmitted(name));
      },
    });
  }

  protected onCitySelected(city: City): void {
    this.loadWeather(++this.requestId, city);
  }

  protected onLocateRequested(): void {
    if (typeof navigator === 'undefined' || !('geolocation' in navigator)) {
      this.geoMessage.set('Não foi possível obter sua localização.');
      return;
    }
    this.geoMessage.set('');
    this.locating.set(true);
    navigator.geolocation.getCurrentPosition(
      (position) => {
        this.locating.set(false);
        const { latitude, longitude } = position.coords;
        this.loadWeather(++this.requestId, null, latitude, longitude);
      },
      (error) => {
        this.locating.set(false);
        this.geoMessage.set(
          error.code === error.PERMISSION_DENIED
            ? 'Permissão de localização negada. Busque pelo nome da cidade.'
            : 'Não foi possível obter sua localização.'
        );
      },
      GEO_OPTIONS
    );
  }

  protected retry(): void {
    this.lastFailedRequest?.();
  }

  private loadWeather(id: number, city: City | null, latitude?: number, longitude?: number): void {
    const request = () => {
      const lat = city ? city.latitude : latitude!;
      const lon = city ? city.longitude : longitude!;
      const name = city ? city.name : 'Sua localização';
      const detail = city
        ? [city.admin1, city.country].filter(Boolean).join(', ')
        : `${latitude!.toFixed(2)}, ${longitude!.toFixed(2)}`;
      this.view.set('loading');
      this.api.getWeather(lat, lon).subscribe({
        next: (weather) => {
          if (id !== this.requestId) {
            return;
          }
          this.weather.set(weather);
          this.placeName.set(name);
          this.placeDetail.set(detail);
          this.view.set('success');
        },
        error: (error: HttpErrorResponse) => {
          if (id !== this.requestId) {
            return;
          }
          this.showError(error, request);
        },
      });
    };
    this.lastFailedRequest = request;
    request();
  }

  private showError(error: HttpErrorResponse, retryRequest: () => void): void {
    this.errorMessage.set(this.errorMessageFor(error));
    this.lastFailedRequest = retryRequest;
    this.view.set('error');
  }

  private errorMessageFor(error: HttpErrorResponse): string {
    if (error.status === 0) {
      return 'Não foi possível conectar ao servidor.';
    }
    if (error.status === 502) {
      return 'Serviço de clima indisponível. Tente novamente em instantes.';
    }
    if (error.status === 504) {
      return 'O serviço de clima demorou para responder. Tente novamente.';
    }
    const detail = (error.error as { detail?: string } | null)?.detail;
    return detail ?? 'Não foi possível conectar ao servidor.';
  }
}
