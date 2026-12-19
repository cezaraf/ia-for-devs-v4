export interface City {
  id: number;
  name: string;
  admin2: string | null;
  admin1: string | null;
  country: string | null;
  latitude: number;
  longitude: number;
}

export interface Weather {
  observedAt: string;
  temperature: number;
  apparentTemperature: number;
  relativeHumidity: number;
  windSpeed: number;
  windDirectionCardinal: 'N' | 'NE' | 'L' | 'SE' | 'S' | 'SO' | 'O' | 'NO';
  weatherCode: number;
  description: string;
  icon: string;
}
