import { ChangeDetectionStrategy, Component } from '@angular/core';

@Component({
  selector: 'app-weather-skeleton',
  imports: [],
  templateUrl: './weather-skeleton.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherSkeleton {}