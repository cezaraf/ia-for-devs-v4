import { ChangeDetectionStrategy, Component } from '@angular/core';

@Component({
  selector: 'app-weather-skeleton',
  templateUrl: './weather-skeleton.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherSkeleton {
  protected readonly indicators = [0, 1, 2];
}
