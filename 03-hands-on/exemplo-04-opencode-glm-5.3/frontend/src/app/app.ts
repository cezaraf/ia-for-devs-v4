import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { WeatherData, WeatherService } from './weather/weather.service';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly weatherService = inject(WeatherService);

  /** Termo digitado no campo de busca. */
  protected readonly query = signal('');
  /** Último clima carregado (null enquanto nada foi buscado). */
  protected readonly weather = signal<WeatherData | null>(null);
  protected readonly loading = signal(false);
  protected readonly locating = signal(false);
  protected readonly error = signal<string | null>(null);
  /** Indica que o resultado veio da geolocalização (cidade pode ser "desconhecida"). */
  protected readonly fromGeolocation = signal(false);

  protected readonly geolocationSupported =
    typeof navigator !== 'undefined' && 'geolocation' in navigator;

  protected onInput(event: Event): void {
    this.query.set((event.target as HTMLInputElement).value);
  }

  protected async search(): Promise<void> {
    const city = this.query().trim();
    if (!city || this.loading()) {
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    this.fromGeolocation.set(false);
    try {
      this.weather.set(await this.weatherService.getByCity(city));
    } catch (err) {
      this.error.set(this.errorMessage(err, 'Não foi possível obter o clima agora.'));
    } finally {
      this.loading.set(false);
    }
  }

  protected async useMyLocation(): Promise<void> {
    if (!this.geolocationSupported || this.locating()) {
      return;
    }
    this.locating.set(true);
    this.error.set(null);
    this.fromGeolocation.set(true);
    try {
      const position = await this.currentPosition();
      this.weather.set(
        await this.weatherService.getByCoordinates(
          position.coords.latitude,
          position.coords.longitude,
        ),
      );
      this.query.set('');
    } catch (err) {
      this.error.set(this.errorMessage(err, 'Não foi possível usar sua localização.'));
      this.fromGeolocation.set(false);
    } finally {
      this.locating.set(false);
    }
  }

  private currentPosition(): Promise<GeolocationPosition> {
    return new Promise((resolve, reject) => {
      navigator.geolocation.getCurrentPosition(resolve, (err) => reject(err), {
        timeout: 10_000,
        maximumAge: 300_000,
      });
    });
  }

  private errorMessage(err: unknown, fallback: string): string {
    if (err instanceof HttpErrorResponse) {
      const body = err.error as { message?: string } | null;
      return body?.message ?? fallback;
    }
    if (err instanceof GeolocationPositionError) {
      return err.code === err.PERMISSION_DENIED
        ? 'Permissão de localização negada pelo navegador.'
        : 'Não foi possível obter sua localização.';
    }
    return fallback;
  }

  /** Emoji resumindo a condição atual (códigos WMO da Open-Meteo). */
  protected emojiFor(weather: WeatherData): string {
    const code = weather.weatherCode;
    const day = weather.isDay;
    if (code === 0) return day ? '☀️' : '🌙';
    if (code === 1) return day ? '🌤️' : '🌙';
    if (code === 2) return day ? '⛅' : '☁️';
    if (code === 3) return '☁️';
    if (code === 45 || code === 48) return '🌫️';
    if (code >= 51 && code <= 57) return '🌦️';
    if (code >= 61 && code <= 67) return '🌧️';
    if ((code >= 71 && code <= 77) || code === 85 || code === 86) return '🌨️';
    if (code >= 80 && code <= 82) return '🌧️';
    if (code >= 95) return '⛈️';
    return '🌡️';
  }

  protected locationLabel(weather: WeatherData): string {
    const parts = [weather.region, weather.country].filter((p): p is string => !!p);
    return parts.join(', ');
  }
}
