import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { City } from './weather.models';

@Component({
  selector: 'app-city-result-list',
  templateUrl: './city-result-list.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CityResultList {
  readonly cities = input.required<City[]>();
  readonly citySelected = output<City>();

  protected subtitle(city: City): string {
    const place = [city.admin1, city.country].filter((p): p is string => !!p).join(', ');
    const town = city.admin2 && city.admin2 !== city.name ? city.admin2 : null;
    return [town, place].filter(Boolean).join(' — ');
  }
}
