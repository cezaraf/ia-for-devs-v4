import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { City, Weather } from './weather.models';

@Component({
  selector: 'app-weather-card',
  templateUrl: './weather-card.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherCard {
  readonly weather = input.required<Weather>();
  /** null = localização do navegador */
  readonly city = input<City | null>(null);
  readonly latitude = input.required<number>();
  readonly longitude = input.required<number>();

  protected readonly title = computed(() => this.city()?.name ?? 'Sua localização');
  protected readonly subtitle = computed(() => {
    const c = this.city();
    return c
      ? [c.admin1, c.country].filter(Boolean).join(', ')
      : `${this.latitude().toFixed(2)}, ${this.longitude().toFixed(2)}`;
  });
  protected readonly temperature = computed(() => Math.round(this.weather().temperature));
  protected readonly apparent = computed(() => Math.round(this.weather().apparentTemperature));
  protected readonly wind = computed(
    () => `${Math.round(this.weather().windSpeed)} km/h ${this.weather().windDirectionCardinal}`,
  );
  protected readonly time = computed(() => this.weather().observedAt.slice(11, 16));
}
