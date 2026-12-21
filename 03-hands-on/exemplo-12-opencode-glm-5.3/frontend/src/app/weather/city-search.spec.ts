import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CitySearch } from './city-search';

describe('CitySearch', () => {
  let fixture: ComponentFixture<CitySearch>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CitySearch],
    }).compileComponents();
    fixture = TestBed.createComponent(CitySearch);
    fixture.detectChanges();
  });

  function type(term: string): void {
    const input = fixture.nativeElement.querySelector('#city') as HTMLInputElement;
    input.value = term;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
  }

  function submitClick(): void {
    (fixture.nativeElement.querySelector('button[type="submit"]') as HTMLButtonElement).click();
    fixture.detectChanges();
  }

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('emits the typed value when submitting', () => {
    let submitted: string | undefined;
    fixture.componentInstance.searchSubmitted.subscribe((value) => (submitted = value));

    type('São José');
    submitClick();

    expect(submitted).toBe('São José');
  });

  it('emits the trimmed value', () => {
    let submitted: string | undefined;
    fixture.componentInstance.searchSubmitted.subscribe((value) => (submitted = value));

    type('  Curitiba  ');
    submitClick();

    expect(submitted).toBe('Curitiba');
  });

  it('shows the inline error and does not emit for short input', () => {
    let submitted: string | undefined;
    fixture.componentInstance.searchSubmitted.subscribe((value) => (submitted = value));

    type('a');
    submitClick();

    expect(submitted).toBeUndefined();
    expect(text()).toContain('Digite ao menos 2 caracteres.');
    const input = fixture.nativeElement.querySelector('#city') as HTMLInputElement;
    expect(input.getAttribute('aria-invalid')).toBe('true');
    expect(input.getAttribute('aria-describedby')).toBe('city-search-error');
  });

  it('clears the inline error after fixing the value and submitting again', () => {
    let submitted: string | undefined;
    fixture.componentInstance.searchSubmitted.subscribe((value) => (submitted = value));

    type('a');
    submitClick();
    expect(text()).toContain('Digite ao menos 2 caracteres.');

    type('Curitiba');
    submitClick();

    expect(submitted).toBe('Curitiba');
    expect(text()).not.toContain('Digite ao menos 2 caracteres.');
  });

  it('emits locateRequested from the location button', () => {
    let located = false;
    fixture.componentInstance.locateRequested.subscribe(() => (located = true));

    const buttons = fixture.nativeElement.querySelectorAll('button');
    const locate = Array.from(buttons as NodeListOf<HTMLButtonElement>).find((button) =>
      button.textContent?.includes('Usar minha localização'),
    )!;
    locate.click();

    expect(located).toBe(true);
  });

  it('marks the input attributes for accessibility', () => {
    const input = fixture.nativeElement.querySelector('#city') as HTMLInputElement;
    expect(input.getAttribute('autocomplete')).toBe('off');
    expect(input.getAttribute('maxlength')).toBe('100');
    expect(input.type).toBe('search');
    expect(input.getAttribute('aria-invalid')).toBeNull();
  });
});
