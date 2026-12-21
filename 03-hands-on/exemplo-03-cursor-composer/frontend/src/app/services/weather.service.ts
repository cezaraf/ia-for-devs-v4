import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { Weather } from '../models/weather.model';

@Injectable({ providedIn: 'root' })
export class WeatherService {
  private readonly apiUrl = '/api/weather';

  constructor(private readonly http: HttpClient) {}

  getByCity(city: string): Observable<Weather> {
    const params = new HttpParams().set('city', city.trim());
    return this.http.get<Weather>(this.apiUrl, { params });
  }

  getByCoordinates(latitude: number, longitude: number): Observable<Weather> {
    const params = new HttpParams()
      .set('latitude', latitude)
      .set('longitude', longitude);
    return this.http.get<Weather>(this.apiUrl, { params });
  }
}