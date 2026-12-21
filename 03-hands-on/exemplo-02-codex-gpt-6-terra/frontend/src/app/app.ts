import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface Weather {
  location: { name: string; admin1?: string; country?: string };
  current: { time: string; temperature_2m: number; apparent_temperature: number; relative_humidity_2m: number; wind_speed_10m: number; weather_code: number };
}

@Component({ selector: 'app-root', imports: [FormsModule], templateUrl: './app.html', styleUrl: './app.css' })
export class App {
  city = '';
  readonly weather = signal<Weather | null>(null);
  readonly loading = signal(false);
  readonly error = signal('');

  async search() {
    const city = this.city.trim();
    if (!city || this.loading()) return;
    this.loading.set(true); this.error.set(''); this.weather.set(null);
    try {
      const response = await fetch(`/api/weather?city=${encodeURIComponent(city)}`);
      if (!response.ok) throw new Error(response.status === 404 ? 'Cidade não encontrada. Tente outro nome.' : 'Não foi possível consultar o clima. Tente novamente.');
      this.weather.set(await response.json() as Weather);
    } catch (error) {
      this.error.set(error instanceof Error ? error.message : 'Não foi possível consultar o clima.');
    } finally { this.loading.set(false); }
  }

  description(code: number): string {
    if (code === 0) return 'Céu limpo';
    if (code <= 3) return 'Parcialmente nublado';
    if (code <= 48) return 'Neblina';
    if (code <= 67 || (code >= 80 && code <= 82)) return 'Chuva';
    if (code <= 77 || (code >= 85 && code <= 86)) return 'Neve';
    if (code >= 95) return 'Trovoadas';
    return 'Condições variáveis';
  }
}
