import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';

/**
 * Componente de erro: ícone e título em vermelho, mensagem do erro e botão "Tentar novamente"
 * que faz o container repetir a última requisição que falhou.
 */
@Component({
  selector: 'app-weather-error',
  templateUrl: './weather-error.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherError {
  readonly message = input.required<string>();
  readonly retryRequested = output<void>();

  protected retry(): void {
    this.retryRequested.emit();
  }
}
