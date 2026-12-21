import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

/** Clima atual consolidado, retornado pelo backend. */
export interface WeatherData {
  city: string | null;
  region: string | null;
  country: string | null;
  latitude: number;
  longitude: number;
  temperature: number;
  apparentTemperature: number;
  humidity: number;
  precipitation: number;
  windSpeed: number;
  weatherCode: number;
  description: string;
  isDay: boolean;
  observedAt: string;
}

/**
 * Serviço de clima. O frontend só conversa com o backend (que por sua vez
 * consulta a Open-Meteo).
 */
@Injectable({ providedIn: 'root' })
export class WeatherService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8083/api/weather';

  /** Busca o clima pelo nome da cidade. */
  getByCity(city: string): Promise<WeatherData> {
    return firstValueFrom(
      this.http.get<WeatherData>(this.apiUrl, {
        params: { city },
      }),
    );
  }

  /** Busca o clima por coordenadas (geolocalização do navegador). */
  getByCoordinates(latitude: number, longitude: number): Promise<WeatherData> {
    return firstValueFrom(
      this.http.get<WeatherData>(this.apiUrl, {
        params: { lat: latitude, lon: longitude },
      }),
    );
  }
}
