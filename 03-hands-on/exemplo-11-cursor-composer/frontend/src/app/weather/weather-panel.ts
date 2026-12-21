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

type PanelState = 'idle' | 'choosing' | 'empty' | 'loading' | 'success' | 'error';

interface Place {
  title: string;
  subtitle: string;
}

@Component({
  selector: 'app-weather-panel',
  imports: [CitySearch, CityResultList, WeatherCard, WeatherError, WeatherSkeleton],
  templateUrl: './weather-panel.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { class: 'block' },
})
export class WeatherPanel {
  private readonly api = inject(WeatherApi);
  private request: Subscription | null = null;
  private lastRequest: (() => void) | null = null;

  protected readonly state = signal<PanelState>('idle');
  protected readonly searching = signal(false);
  protected readonly locating = signal(false);
  protected readonly cities = signal<City[]>([]);
  protected readonly query = signal('');
  protected readonly weather = signal<Weather | null>(null);
  protected readonly place = signal<Place>({ title: '', subtitle: '' });
  protected readonly errorMessage = signal('');
  protected readonly geoMessage = signal('');

  protected search(name: string): void {
    this.begin();
    this.lastRequest = () => this.search(name);
    this.searching.set(true);
    this.request = this.api.searchCities(name).subscribe({
      next: (cities) => {
        this.searching.set(false);
        this.query.set(name);
        this.cities.set(cities);
        if (cities.length === 1) {
          this.selectCity(cities[0]);
        } else {
          this.state.set(cities.length === 0 ? 'empty' : 'choosing');
        }
      },
      error: (e) => this.fail(e),
    });
  }

  protected selectCity(city: City): void {
    const subtitle = [city.admin1, city.country].filter(Boolean).join(', ');
    this.loadWeather({ title: city.name, subtitle }, city.latitude, city.longitude);
  }

  protected locate(): void {
    this.geoMessage.set('');
    if (typeof navigator === 'undefined' || !('geolocation' in navigator)) {
      this.geoMessage.set('Não foi possível obter sua localização.');
      return;
    }
    this.locating.set(true);
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => {
        this.locating.set(false);
        const { latitude, longitude } = coords;
        this.loadWeather(
          { title: 'Sua localização', subtitle: `${latitude.toFixed(2)}, ${longitude.toFixed(2)}` },
          latitude,
          longitude,
        );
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

  protected retry(): void {
    this.lastRequest?.();
  }

  private loadWeather(place: Place, latitude: number, longitude: number): void {
    this.begin();
    this.lastRequest = () => this.loadWeather(place, latitude, longitude);
    this.state.set('loading');
    this.request = this.api.getWeather(latitude, longitude).subscribe({
      next: (weather) => {
        this.place.set(place);
        this.weather.set(weather);
        this.state.set('success');
      },
      error: (e) => this.fail(e),
    });
  }

  /** Cancela a requisição anterior: resposta antiga nunca sobrescreve a mais nova. */
  private begin(): void {
    this.request?.unsubscribe();
    this.searching.set(false);
    this.geoMessage.set('');
  }

  private fail(e: unknown): void {
    this.searching.set(false);
    const status = e instanceof HttpErrorResponse ? e.status : 0;
    this.errorMessage.set(
      status === 0
        ? 'Não foi possível conectar ao servidor.'
        : status === 504
          ? 'O serviço de clima demorou para responder. Tente novamente.'
          : status === 400
            ? ((e as HttpErrorResponse).error?.detail ?? 'Requisição inválida.')
            : 'Serviço de clima indisponível. Tente novamente em instantes.',
    );
    this.state.set('error');
  }
}
