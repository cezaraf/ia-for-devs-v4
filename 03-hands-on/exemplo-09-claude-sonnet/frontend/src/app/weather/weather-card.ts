import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { Weather } from './weather.models';

@Component({
  selector: 'app-weather-card',
  templateUrl: './weather-card.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherCard {
  readonly weather = input.required<Weather>();
  readonly title = input.required<string>();
  readonly subtitle = input('');

  protected readonly time = computed(() => this.weather().observedAt.slice(11, 16));
  protected readonly temperature = computed(() => Math.round(this.weather().temperature));
  protected readonly apparent = computed(() => Math.round(this.weather().apparentTemperature));
  protected readonly wind = computed(
    () => `${Math.round(this.weather().windSpeed)} km/h ${this.weather().windDirectionCardinal}`,
  );
}
