import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { City, Weather } from './weather.models';
@Injectable({ providedIn: 'root' })
export class WeatherApi {
  private http = inject(HttpClient);
  cities(name: string) { return this.http.get<City[]>('/api/cities', { params: { name } }); }
  weather(latitude: number, longitude: number) { return this.http.get<Weather>('/api/weather', { params: { latitude, longitude } }); }
}
