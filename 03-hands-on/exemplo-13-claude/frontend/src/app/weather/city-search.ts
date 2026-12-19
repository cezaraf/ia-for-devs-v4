import { ChangeDetectionStrategy, Component, input, output, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-city-search',
  imports: [ReactiveFormsModule],
  templateUrl: './city-search.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CitySearch {
  readonly searching = input(false);
  readonly locating = input(false);
  readonly searchSubmitted = output<string>();
  readonly locateRequested = output<void>();

  protected readonly form = new FormGroup({ name: new FormControl('', { nonNullable: true }) });
  protected readonly error = signal<string | null>(null);

  protected onSubmit(): void {
    const term = this.form.controls.name.value.trim();
    if (term.length < 2) {
      this.error.set('Digite ao menos 2 caracteres.');
      return;
    }
    this.error.set(null);
    this.searchSubmitted.emit(term);
  }
}
