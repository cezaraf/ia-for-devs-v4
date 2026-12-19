import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { City, Weather } from './weather.models';

@Component({
  selector: 'app-weather-card',
  templateUrl: './weather-card.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherCard {
  readonly weather = input.required<Weather>();
  readonly city = input<City | null>(null);
  readonly latitude = input.required<number>();
  readonly longitude = input.required<number>();

  protected readonly title = computed(() => this.city()?.name ?? 'Sua localização');
  protected readonly subtitle = computed(() => {
    const c = this.city();
    if (!c) return `${this.latitude().toFixed(2)}, ${this.longitude().toFixed(2)}`;
    return [c.admin1, c.country].filter((p): p is string => !!p).join(', ');
  });
  protected readonly temperature = computed(() => Math.round(this.weather().temperature) + '°C');
  protected readonly apparent = computed(
    () => Math.round(this.weather().apparentTemperature) + '°C',
  );
  protected readonly wind = computed(
    () => `${Math.round(this.weather().windSpeed)} km/h ${this.weather().windDirectionCardinal}`,
  );
  protected readonly time = computed(() => this.weather().observedAt.slice(11, 16));
}
