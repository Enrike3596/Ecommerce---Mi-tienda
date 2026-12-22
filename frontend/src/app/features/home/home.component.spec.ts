import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HomeComponent } from './home.component';

describe('HomeComponent', () => {
  let fixture: ComponentFixture<HomeComponent>;

  beforeEach(async () => {
    vi.useFakeTimers();
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [HomeComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();
  });

  afterEach(() => {
    fixture.destroy();
    vi.useRealTimers();
    localStorage.clear();
    document.body.style.overflow = '';
  });

  const host = () => fixture.nativeElement as HTMLElement;

  it('compone todas las secciones de la página de inicio en orden', () => {
    const children = Array.from(host().children).map((el) => el.tagName.toLowerCase());
    expect(children).toEqual([
      'app-hero',
      'section',
      'div',
      'app-catalog',
      'app-editorial',
      'app-reviews',
      'app-contact',
    ]);

    expect(host().querySelector('app-hero')).toBeTruthy();
    expect(host().querySelector('app-catalog')).toBeTruthy();
    expect(host().querySelector('app-editorial')).toBeTruthy();
    expect(host().querySelector('app-reviews')).toBeTruthy();
    expect(host().querySelector('app-contact')).toBeTruthy();
  });

  it('muestra los cuatro beneficios y la franja de valores duplicada para el marquee', () => {
    const text = host().textContent ?? '';
    expect(text).toContain('Envío gratis');
    expect(text).toContain('En compras superiores a $500.000');
    expect(text).toContain('Devoluciones fáciles');
    expect(text).toContain('30 días para cambiar de opinión');
    expect(text).toContain('Pago 100% seguro');
    expect(text).toContain('Tarjetas, PSE y Nequi');
    expect(text).toContain('Asesoría real');
    expect(text).toContain('Te ayudamos a elegir tu talla');

    const matches = (text.match(/Diseñado en Bogotá/g) ?? []).length;
    expect(matches).toBe(2);
    expect(text).toContain('Tejidos certificados');
    expect(text).toContain('Series limitadas');
    expect(text).toContain('Hecho para durar');
    expect(text).toContain('Envíos a todo el país');
  });
});
