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

  protected detail(city: City): string {
    const region = [city.admin1, city.country].filter(Boolean).join(', ');
    const municipality = city.admin2 && city.admin2 !== city.name ? city.admin2 : null;
    return [municipality, region].filter(Boolean).join(' — ');
  }
}
