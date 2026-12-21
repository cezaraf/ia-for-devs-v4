import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';

@Component({
  selector: 'app-weather-error',
  imports: [],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './weather-error.html',
})
export class WeatherError {
  readonly message = input.required<string>();
  readonly retryRequested = output<void>();

  retry(): void {
    this.retryRequested.emit();
  }
}
