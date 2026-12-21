import { ChangeDetectionStrategy, Component, input, output, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-city-search',
  imports: [ReactiveFormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './city-search.html',
})
export class CitySearch {
  readonly searching = input(false);
  readonly locating = input(false);
  readonly searchSubmitted = output<string>();
  readonly locateRequested = output<void>();

  readonly form = new FormGroup({ name: new FormControl('', { nonNullable: true }) });
  protected readonly invalidLength = signal(false);

  submit(): void {
    const name = this.form.controls.name.value.trim();
    if (name.length < 2 || name.length > 100) {
      this.invalidLength.set(true);
      return;
    }
    this.invalidLength.set(false);
    this.searchSubmitted.emit(name);
  }

  locate(): void {
    this.locateRequested.emit();
  }
}
