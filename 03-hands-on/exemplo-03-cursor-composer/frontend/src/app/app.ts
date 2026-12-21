import { Component } from '@angular/core';

import { WeatherPanel } from './components/weather-panel/weather-panel';

@Component({
  selector: 'app-root',
  imports: [WeatherPanel],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {}