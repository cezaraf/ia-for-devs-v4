import { ChangeDetectionStrategy, Component } from '@angular/core';

@Component({
  selector: 'app-weather-skeleton',
  imports: [],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './weather-skeleton.html',
})
export class WeatherSkeleton {}
