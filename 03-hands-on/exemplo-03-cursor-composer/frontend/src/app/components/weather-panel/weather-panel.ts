import { DecimalPipe, isPlatformBrowser } from '@angular/common';
import { Component, inject, PLATFORM_ID, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Weather } from '../../models/weather.model';
import { WeatherService } from '../../services/weather.service';

@Component({
  selector: 'app-weather-panel',
  imports: [DecimalPipe, FormsModule],
  templateUrl: './weather-panel.html',
  styleUrl: './weather-panel.css',
})
export class WeatherPanel {
  private readonly weatherService = inject(WeatherService);
  private readonly platformId = inject(PLATFORM_ID);

  protected city = '';
  protected readonly weather = signal<Weather | null>(null);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly geoHint = signal<string | null>(null);

  protected search(): void {
    const trimmed = this.city.trim();
    if (!trimmed) {
      this.error.set('Digite o nome de uma cidade.');
      return;
    }
    this.fetchWeather(() => this.weatherService.getByCity(trimmed));
  }

  protected useMyLocation(): void {
    this.trySuggestCityFromGeolocation(true);
  }

  private trySuggestCityFromGeolocation(loadWeather = false): void {
    if (!isPlatformBrowser(this.platformId) || !navigator.geolocation) {
      if (loadWeather) {
        this.error.set('Geolocalização não está disponível neste navegador.');
      }
      return;
    }

    navigator.geolocation.getCurrentPosition(
      (position) => {
        const { latitude, longitude } = position.coords;
        this.fetchWeather(
          () => this.weatherService.getByCoordinates(latitude, longitude),
          (data) => {
            if (data.suggestedCity) {
              this.city = data.suggestedCity;
              this.geoHint.set(`Cidade sugerida a partir da sua localização.`);
            } else {
              this.geoHint.set('Clima carregado para sua posição atual.');
            }
          },
        );
      },
      () => {
        if (loadWeather) {
          this.error.set('Não foi possível obter sua localização.');
        }
      },
      { enableHighAccuracy: false, timeout: 10000 },
    );
  }

  private fetchWeather(
    request: () => ReturnType<WeatherService['getByCity']>,
    onSuccess?: (weather: Weather) => void,
  ): void {
    this.loading.set(true);
    this.error.set(null);

    request().subscribe({
      next: (data) => {
        this.weather.set(data);
        this.loading.set(false);
        onSuccess?.(data);
      },
      error: (err) => {
        this.weather.set(null);
        this.loading.set(false);
        const message =
          err?.error?.message ??
          err?.message ??
          'Não foi possível buscar o clima.';
        this.error.set(typeof message === 'string' ? message : 'Erro ao buscar o clima.');
      },
    });
  }

  protected formatObservedAt(iso: string): string {
    return new Intl.DateTimeFormat('pt-BR', {
      dateStyle: 'medium',
      timeStyle: 'short',
    }).format(new Date(iso));
  }

  protected locationLine(data: Weather): string {
    const parts = [data.city, data.admin1, data.country].filter(Boolean);
    return parts.join(', ');
  }
}