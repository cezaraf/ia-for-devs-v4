import { ChangeDetectionStrategy, Component, input, output, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';

/**
 * Formulário de busca: valida 2–100 caracteres (após trim) com erro inline e emite apenas
 * `searchSubmitted(nome)` e `locateRequested()`.
 */
@Component({
  selector: 'app-city-search',
  imports: [ReactiveFormsModule],
  templateUrl: './city-search.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CitySearch {
  protected readonly cityControl = new FormControl('', { nonNullable: true });
  protected readonly searchFailed = signal(false);

  readonly searchSubmitted = output<string>();
  readonly locateRequested = output<void>();
  readonly searching = input(false);
  readonly locating = input(false);

  protected onSubmit(event: Event): void {
    event.preventDefault();
    const value = this.cityControl.value.trim();
    if (value.length < 2 || value.length > 100) {
      this.searchFailed.set(true);
      return;
    }
    this.searchFailed.set(false);
    this.searchSubmitted.emit(value);
  }

  protected onInput(): void {
    const value = this.cityControl.value.trim();
    if (this.searchFailed() && value.length >= 2 && value.length <= 100) {
      this.searchFailed.set(false);
    }
  }

  protected locate(): void {
    this.locateRequested.emit();
  }
}
