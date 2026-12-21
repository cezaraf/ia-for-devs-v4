import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { Weather } from './weather.models';

@Component({
  selector: 'app-weather-card',
  imports: [],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './weather-card.html',
})
export class WeatherCard {
  readonly weather = input.required<Weather>();
  readonly placeName = input.required<string>();
  readonly placeDetail = input.required<string>();

  get observedTime(): string {
    return this.weather().observedAt.slice(11, 16);
  }

  get temperatureText(): string {
    return `${Math.round(this.weather().temperature)}°C`;
  }

  get apparentTemperatureText(): string {
    return `${Math.round(this.weather().apparentTemperature)}°C`;
  }

  get windText(): string {
    return `${this.weather().windSpeed} km/h ${this.weather().windDirectionCardinal}`;
  }
}
