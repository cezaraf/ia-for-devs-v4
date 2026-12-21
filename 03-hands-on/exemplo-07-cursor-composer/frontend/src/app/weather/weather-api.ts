import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { City, Weather } from './weather.models';

@Injectable({ providedIn: 'root' })
export class WeatherApi {
  private readonly http = inject(HttpClient);

  searchCities(name: string): Observable<City[]> {
    const params = new HttpParams().set('name', name);
    return this.http.get<City[]>('/api/cities', { params });
  }

  getWeather(latitude: number, longitude: number): Observable<Weather> {
    const params = new HttpParams()
      .set('latitude', String(latitude))
      .set('longitude', String(longitude));
    return this.http.get<Weather>('/api/weather', { params });
  }
}