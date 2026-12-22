import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RatingStarsComponent } from './rating-stars.component';

describe('RatingStarsComponent', () => {
  let fixture: ComponentFixture<RatingStarsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RatingStarsComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(RatingStarsComponent);
  });

  const host = () => fixture.nativeElement as HTMLElement;
  const stars = () => Array.from(host().querySelectorAll('svg'));

  it('muestra cinco estrellas y una etiqueta accesible con el valor', () => {
    fixture.componentRef.setInput('value', 4);
    fixture.detectChanges();

    const wrapper = host().querySelector('[role="img"]');
    expect(wrapper?.getAttribute('aria-label')).toBe('Valoración de 4 sobre 5');
    expect(stars()).toHaveLength(5);
    expect(stars().filter((star) => star.classList.contains('text-amber-400'))).toHaveLength(4);
    expect(host().querySelector('span')).toBeNull();
  });

  it('redondea el relleno al entero más cercano', () => {
    fixture.componentRef.setInput('value', 3.2);
    fixture.detectChanges();
    expect(stars().filter((star) => star.classList.contains('text-amber-400'))).toHaveLength(3);

    fixture.componentRef.setInput('value', 3.6);
    fixture.detectChanges();
    expect(stars().filter((star) => star.classList.contains('text-amber-400'))).toHaveLength(4);
  });

  it('muestra el valor numérico con un decimal cuando showValue está activo', () => {
    fixture.componentRef.setInput('value', 4.7);
    fixture.componentRef.setInput('showValue', true);
    fixture.detectChanges();

    const valueLabel = host().querySelector('span');
    expect(valueLabel?.textContent?.trim()).toBe('4.7');
    expect(host().querySelector('[role="img"]')?.getAttribute('aria-label')).toBe(
      'Valoración de 4.7 sobre 5',
    );
  });

  it('cambia el tamaño de las estrellas entre sm y md', () => {
    fixture.componentRef.setInput('value', 5);
    fixture.detectChanges();
    expect(stars().every((star) => star.classList.contains('h-3.5'))).toBe(true);

    fixture.componentRef.setInput('size', 'md');
    fixture.detectChanges();
    expect(stars().every((star) => star.classList.contains('h-4'))).toBe(true);
    expect(stars().every((star) => star.classList.contains('text-amber-400'))).toBe(true);
  });
});
