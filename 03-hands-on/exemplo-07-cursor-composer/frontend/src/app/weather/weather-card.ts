import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { City, Weather } from './weather.models';

@Component({
  selector: 'app-weather-card',
  imports: [],
  templateUrl: './weather-card.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherCard {
  protected readonly Math = Math;

  readonly weather = input.required<Weather>();
  readonly city = input<City | null>(null);
  readonly usingDeviceLocation = input(false);
  readonly deviceLatitude = input<number | null>(null);
  readonly deviceLongitude = input<number | null>(null);

  protected readonly placeTitle = computed(() => {
    if (this.usingDeviceLocation()) {
      const lat = this.deviceLatitude();
      const lon = this.deviceLongitude();
      if (lat != null && lon != null) {
        return `Sua localização (${lat.toFixed(2)}, ${lon.toFixed(2)})`;
      }
      return 'Sua localização';
    }
    return this.city()?.name ?? '';
  });

  protected readonly placeSubtitle = computed(() => {
    if (this.usingDeviceLocation()) {
      return '';
    }
    const city = this.city();
    if (!city) {
      return '';
    }
    return [city.admin1, city.country].filter(Boolean).join(', ');
  });

  protected readonly observedTime = computed(() => {
    const raw = this.weather().observedAt;
    const timePart = raw.includes('T') ? raw.split('T')[1] : raw;
    const [hour, minute] = timePart.split(':');
    return `${hour}:${minute}`;
  });

  protected readonly temperatureRounded = computed(() =>
    Math.round(this.weather().temperature),
  );
}