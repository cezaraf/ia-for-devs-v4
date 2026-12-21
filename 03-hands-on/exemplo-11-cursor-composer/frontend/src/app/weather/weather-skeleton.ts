import { ChangeDetectionStrategy, Component } from '@angular/core';

@Component({
  selector: 'app-weather-skeleton',
  templateUrl: './weather-skeleton.html',
  styleUrl: './weather-skeleton.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherSkeleton {}
