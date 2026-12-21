import { ChangeDetectionStrategy, Component, output } from '@angular/core';
import { input } from '@angular/core';
import { City } from './weather.models';

@Component({
  selector: 'app-city-result-list',
  imports: [],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './city-result-list.html',
})
export class CityResultList {
  readonly cities = input.required<City[]>();
  readonly citySelected = output<City>();

  region(city: City): string {
    const parts: string[] = [];
    if (city.admin2 && city.admin2 !== city.name) {
      parts.push(city.admin2);
    }
    const stateCountry = [city.admin1, city.country].filter(Boolean).join(', ');
    return stateCountry ? (parts.length ? `${parts[0]} — ${stateCountry}` : stateCountry) : '';
  }

  select(city: City): void {
    this.citySelected.emit(city);
  }
}
