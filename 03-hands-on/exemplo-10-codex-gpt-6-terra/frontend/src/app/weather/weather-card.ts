import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { City, Weather } from './weather.models';
@Component({ selector: 'app-weather-card', imports: [DecimalPipe], templateUrl: './weather-card.html', changeDetection: ChangeDetectionStrategy.OnPush })
export class WeatherCard {
  readonly weather = input.required<Weather>(); readonly city = input<City | null>(null); readonly latitude = input.required<number>(); readonly longitude = input.required<number>();
  region() { return [this.city()?.admin1, this.city()?.country].filter(Boolean).join(', '); }
  round(value: number) { return Math.round(value); }
}
