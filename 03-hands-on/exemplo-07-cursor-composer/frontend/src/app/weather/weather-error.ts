import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';

@Component({
  selector: 'app-weather-error',
  imports: [],
  templateUrl: './weather-error.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherError {
  readonly message = input.required<string>();
  readonly retryRequested = output();

  protected onRetry(): void {
    this.retryRequested.emit();
  }
}