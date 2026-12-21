import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CityResultList } from './city-result-list';
import { City } from './weather.models';

describe('CityResultList', () => {
  let fixture: ComponentFixture<CityResultList>;

  const cities: City[] = [
    {
      id: 1,
      name: 'São José',
      admin2: 'São José',
      admin1: 'Santa Catarina',
      country: 'Brasil',
      latitude: -27.5,
      longitude: -48.5,
    },
    {
      id: 2,
      name: 'São José',
      admin2: 'Braço do Norte',
      admin1: 'Santa Catarina',
      country: 'Brasil',
      latitude: -28.25,
      longitude: -49.25,
    },
    {
      id: 3,
      name: 'São José',
      admin2: null,
      admin1: null,
      country: null,
      latitude: 1,
      longitude: 2,
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CityResultList],
    }).compileComponents();
    fixture = TestBed.createComponent(CityResultList);
    fixture.componentRef.setInput('cities', cities);
    fixture.detectChanges();
  });

  it('omits the municipality when it is null or equals the name', () => {
    const options = fixture.nativeElement.querySelectorAll('button');
    expect(options[0].textContent).toContain('Santa Catarina, Brasil');
    expect(options[1].textContent).toContain('Braço do Norte — Santa Catarina, Brasil');
    expect(options[2].textContent?.trim()).toBe('São José');
  });

  it('emits the selected city', () => {
    let selected: City | undefined;
    fixture.componentInstance.citySelected.subscribe((city) => (selected = city));

    (fixture.nativeElement.querySelectorAll('button')[1] as HTMLButtonElement).click();

    expect(selected).toEqual(cities[1]);
  });
});
