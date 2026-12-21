import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { City } from './weather.models';
@Component({ selector: 'app-city-result-list', templateUrl: './city-result-list.html', changeDetection: ChangeDetectionStrategy.OnPush })
export class CityResultList {
  readonly cities = input.required<City[]>(); readonly citySelected = output<City>();
  details(city: City) { const region = [city.admin1, city.country].filter(Boolean).join(', '); return [city.admin2 && city.admin2 !== city.name ? city.admin2 : null, region].filter(Boolean).join(' — '); }
}
