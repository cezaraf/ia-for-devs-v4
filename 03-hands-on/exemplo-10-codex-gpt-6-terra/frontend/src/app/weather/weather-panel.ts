import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Subscription } from 'rxjs';
import { WeatherApi } from './weather-api';
import { City, Weather } from './weather.models';
import { CitySearch } from './city-search'; import { CityResultList } from './city-result-list'; import { WeatherCard } from './weather-card'; import { WeatherError } from './weather-error'; import { WeatherSkeleton } from './weather-skeleton';
type State = 'idle' | 'choosing' | 'empty' | 'loading' | 'success' | 'error';
@Component({ selector: 'app-weather-panel', imports: [CitySearch, CityResultList, WeatherCard, WeatherError, WeatherSkeleton], templateUrl: './weather-panel.html', changeDetection: ChangeDetectionStrategy.OnPush })
export class WeatherPanel {
  private api = inject(WeatherApi); private destroy = inject(DestroyRef); private request?: Subscription; private generation = 0; private retryAction?: () => void;
  readonly state = signal<State>('idle'); readonly searching = signal(false); readonly locating = signal(false); readonly locationMessage = signal(''); readonly cities = signal<City[]>([]); readonly weather = signal<Weather | null>(null); readonly city = signal<City | null>(null); readonly latitude = signal(0); readonly longitude = signal(0); readonly query = signal(''); readonly error = signal('');
  constructor() { this.destroy.onDestroy(() => { this.generation++; this.request?.unsubscribe(); }); }
  private cancel() { this.generation++; this.request?.unsubscribe(); this.searching.set(false); this.locating.set(false); }
  search(name: string) { this.cancel(); this.locationMessage.set(''); this.query.set(name); this.searching.set(true); this.retryAction = () => this.search(name); this.request = this.api.cities(name).subscribe({ next: cities => { this.searching.set(false); if (!cities.length) this.state.set('empty'); else if (cities.length === 1) this.select(cities[0]); else { this.cities.set(cities); this.state.set('choosing'); } }, error: e => this.fail(e) }); }
  select(city: City) { this.load(city.latitude, city.longitude, city); }
  load(lat: number, lon: number, city: City | null) { this.cancel(); this.latitude.set(lat); this.longitude.set(lon); this.city.set(city); this.state.set('loading'); this.retryAction = () => this.load(lat, lon, city); this.request = this.api.weather(lat, lon).subscribe({ next: result => { this.weather.set(result); this.state.set('success'); }, error: e => this.fail(e) }); }
  retry() { this.retryAction?.(); }
  fail(error: HttpErrorResponse) { this.searching.set(false); this.error.set(error.status === 502 ? 'Serviço de clima indisponível. Tente novamente em instantes.' : error.status === 504 ? 'O serviço de clima demorou para responder. Tente novamente.' : error.status === 0 ? 'Não foi possível conectar ao servidor.' : error.error?.detail || 'Não foi possível conectar ao servidor.'); this.state.set('error'); }
  locate() { this.cancel(); this.locationMessage.set(''); const generation = this.generation; if (typeof navigator === 'undefined' || !('geolocation' in navigator)) { this.locationMessage.set('Não foi possível obter sua localização.'); return; } this.locating.set(true); navigator.geolocation.getCurrentPosition(position => { if (generation !== this.generation) return; this.locating.set(false); this.load(position.coords.latitude, position.coords.longitude, null); }, error => { if (generation !== this.generation) return; this.locating.set(false); this.locationMessage.set(error.code === 1 ? 'Permissão de localização negada. Busque pelo nome da cidade.' : 'Não foi possível obter sua localização.'); }, { enableHighAccuracy: false, timeout: 10000, maximumAge: 600000 }); }
}
