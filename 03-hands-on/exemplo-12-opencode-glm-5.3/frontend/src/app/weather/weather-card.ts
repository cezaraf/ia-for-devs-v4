import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { City, Weather } from './weather.models';

/**
 * Painel do clima atual: local (ou "Sua localização" com coordenadas), condição com ícone,
 * temperatura, indicadores e horário local da medição.
 */
@Component({
  selector: 'app-weather-card',
  templateUrl: './weather-card.html',
  styleUrl: './weather-card.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherCard {
  readonly weather = input.required<Weather>();
  readonly city = input<City | null>(null);
  readonly latitude = input<number | null>(null);
  readonly longitude = input<number | null>(null);

  protected readonly title = computed(() => this.city()?.name ?? 'Sua localização');

  protected readonly subtitle = computed(() => {
    const city = this.city();
    if (city) {
      return [city.admin1, city.country].filter((part): part is string => part !== null).join(', ');
    }
    return `${this.latitude()?.toFixed(2) ?? '0,00'}, ${this.longitude()?.toFixed(2) ?? '0,00'}`;
  });

  protected readonly temperature = computed(() => `${Math.round(this.weather().temperature)}°C`);

  protected readonly apparentTemperature = computed(
    () => `${this.weather().apparentTemperature}°C`,
  );

  protected readonly humidity = computed(() => `${this.weather().relativeHumidity}%`);

  protected readonly wind = computed(
    () => `${Math.round(this.weather().windSpeed)} km/h ${this.weather().windDirectionCardinal}`,
  );

  protected readonly observedAt = computed(() => this.weather().observedAt.slice(11, 16));
}
