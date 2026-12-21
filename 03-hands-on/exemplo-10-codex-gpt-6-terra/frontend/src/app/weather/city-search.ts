import { ChangeDetectionStrategy, Component, input, output, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
@Component({ selector: 'app-city-search', imports: [ReactiveFormsModule], templateUrl: './city-search.html', changeDetection: ChangeDetectionStrategy.OnPush })
export class CitySearch {
  readonly searching = input(false); readonly locating = input(false);
  readonly searchSubmitted = output<string>(); readonly locateRequested = output<void>();
  readonly name = new FormControl('', { nonNullable: true }); readonly invalid = signal(false);
  submit() { const value = this.name.value.trim(); this.invalid.set(value.length < 2 || value.length > 100); if (!this.invalid()) this.searchSubmitted.emit(value); }
}
