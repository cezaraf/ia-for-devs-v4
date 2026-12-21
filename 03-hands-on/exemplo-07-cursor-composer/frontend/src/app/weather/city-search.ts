import { ChangeDetectionStrategy, Component, input, output, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-city-search',
  imports: [ReactiveFormsModule],
  templateUrl: './city-search.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CitySearch {
  readonly searching = input(false);
  readonly locating = input(false);
  readonly inlineMessage = input<string | null>(null);

  readonly searchSubmitted = output<string>();
  readonly locateRequested = output();

  protected readonly queryControl = new FormControl('', {
    nonNullable: true,
    validators: [Validators.maxLength(100)],
  });

  protected readonly validationError = signal<string | null>(null);

  protected onSubmit(): void {
    const trimmed = this.queryControl.value.trim();
    if (trimmed.length < 2) {
      this.validationError.set('Digite ao menos 2 caracteres.');
      return;
    }
    this.validationError.set(null);
    this.searchSubmitted.emit(trimmed);
  }

  protected onLocate(): void {
    this.locateRequested.emit();
  }

  protected onEnter(event: Event): void {
    event.preventDefault();
    this.onSubmit();
  }
}