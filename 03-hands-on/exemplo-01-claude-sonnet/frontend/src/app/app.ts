import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';

interface Weather {
  city: string;
  country: string | null;
  current: {
    time: string;
    temperature_2m: number;
    apparent_temperature: number;
    relative_humidity_2m: number;
    wind_speed_10m: number;
    weather_code: number;
  };
}

// WMO weather codes (Open-Meteo) -> label
const WMO: Record<number, string> = {
  0: 'Céu limpo', 1: 'Predominantemente limpo', 2: 'Parcialmente nublado', 3: 'Nublado',
  45: 'Neblina', 48: 'Neblina com geada',
  51: 'Garoa fraca', 53: 'Garoa', 55: 'Garoa forte', 56: 'Garoa congelante', 57: 'Garoa congelante forte',
  61: 'Chuva fraca', 63: 'Chuva', 65: 'Chuva forte', 66: 'Chuva congelante', 67: 'Chuva congelante forte',
  71: 'Neve fraca', 73: 'Neve', 75: 'Neve forte', 77: 'Grãos de neve',
  80: 'Pancadas fracas', 81: 'Pancadas de chuva', 82: 'Pancadas fortes',
  85: 'Pancadas de neve', 86: 'Pancadas de neve fortes',
  95: 'Tempestade', 96: 'Tempestade com granizo', 99: 'Tempestade com granizo forte',
};

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private readonly http = inject(HttpClient);

  protected city = '';
  protected readonly weather = signal<Weather | null>(null);
  protected readonly error = signal('');
  protected readonly loading = signal(false);
  protected readonly canLocate = typeof navigator !== 'undefined' && 'geolocation' in navigator;

  protected describe(code: number) {
    return WMO[code] ?? `Código ${code}`;
  }

  protected search() {
    if (this.city.trim()) this.load({ city: this.city.trim() });
  }

  protected locate() {
    navigator.geolocation.getCurrentPosition(
      p => this.load({ lat: p.coords.latitude, lon: p.coords.longitude }),
      () => this.error.set('Não foi possível obter sua localização.'),
    );
  }

  private load(params: Record<string, string | number>) {
    this.loading.set(true);
    this.error.set('');
    this.http.get<Weather>('/api/weather', { params }).subscribe({
      next: w => { this.weather.set(w); this.loading.set(false); },
      error: (e: HttpErrorResponse) => {
        this.weather.set(null);
        this.error.set(e.status === 404 ? 'Cidade não encontrada.' : 'Erro ao buscar o clima. Tente novamente.');
        this.loading.set(false);
      },
    });
  }
}
