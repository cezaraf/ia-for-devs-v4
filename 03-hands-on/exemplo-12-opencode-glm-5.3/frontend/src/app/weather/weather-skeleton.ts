import { ChangeDetectionStrategy, Component } from '@angular/core';

/**
 * Placeholder de carregamento com a mesma estrutura de blocos e as mesmas alturas de linha do
 * WeatherCard (mesma altura final nos dois breakpoints).
 */
@Component({
  selector: 'app-weather-skeleton',
  templateUrl: './weather-skeleton.html',
  styleUrl: './weather-skeleton.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WeatherSkeleton {}
