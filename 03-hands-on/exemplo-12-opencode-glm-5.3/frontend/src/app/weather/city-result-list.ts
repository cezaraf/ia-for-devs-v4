import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';

import { City } from './weather.models';

/**
 * Lista de até 5 candidatas; cada item é um botão com o nome e a linha de localização
 * (município — estado, país), que distingue homônimos. Emite `citySelected(cidade)`.
 */
@Component({
  selector: 'app-city-result-list',
  templateUrl: './city-result-list.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CityResultList {
  readonly cities = input.required<City[]>();
  readonly citySelected = output<City>();

  protected select(city: City): void {
    this.citySelected.emit(city);
  }

  protected locationLine(city: City): string {
    const parts: string[] = [];
    if (city.admin1) {
      parts.push(city.admin1);
    }
    if (city.country) {
      parts.push(city.country);
    }
    const tail = parts.join(', ');
    const admin2 = city.admin2 && city.admin2 !== city.name ? city.admin2 : null;
    return admin2 ? `${admin2} — ${tail}` : tail;
  }
}
