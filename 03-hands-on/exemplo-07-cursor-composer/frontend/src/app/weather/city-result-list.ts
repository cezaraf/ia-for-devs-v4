import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';

import { City } from './weather.models';

@Component({
  selector: 'app-city-result-list',
  imports: [],
  templateUrl: './city-result-list.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CityResultList {
  readonly cities = input.required<City[]>();
  readonly citySelected = output<City>();

  protected subtitle(city: City): string {
    const parts: string[] = [];
    const showAdmin2 =
      city.admin2 && city.admin2.toLowerCase() !== city.name.toLowerCase();
    if (showAdmin2 && city.admin2) {
      parts.push(city.admin2);
    }
    const region = [city.admin1, city.country].filter(Boolean).join(', ');
    if (region) {
      parts.push(region);
    }
    return parts.join(' — ');
  }

  protected select(city: City): void {
    this.citySelected.emit(city);
  }
}