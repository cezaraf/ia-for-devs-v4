import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';

@Component({
  selector: 'app-weather-error',
  templateUrl: './weather-error.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherError {
  readonly message = input.required<string>();
  readonly retryRequested = output<void>();
}
