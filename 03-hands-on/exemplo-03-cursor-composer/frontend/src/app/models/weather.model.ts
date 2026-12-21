export interface Weather {
  city: string;
  country: string | null;
  admin1: string | null;
  latitude: number;
  longitude: number;
  observedAt: string;
  temperatureCelsius: number;
  apparentTemperatureCelsius: number;
  relativeHumidityPercent: number;
  windSpeedKmh: number;
  weatherCode: number;
  weatherDescription: string;
  suggestedCity: string | null;
}