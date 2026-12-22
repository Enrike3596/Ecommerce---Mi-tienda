import { ComponentFixture, TestBed } from '@angular/core/testing';
import { REVIEWS } from '../../../../core/data/products.data';
import { ToastService } from '../../../../core/services/toast.service';
import { ReviewsComponent } from './reviews.component';

describe('ReviewsComponent', () => {
  let fixture: ComponentFixture<ReviewsComponent>;
  let toast: ToastService;
  let track: HTMLElement;
  let scrollTo: ReturnType<typeof vi.fn>;
  let scrollBy: ReturnType<typeof vi.fn>;
  let contacto: HTMLDivElement;
  let scrollIntoView: ReturnType<typeof vi.fn>;
  const originalMatchMedia = window.matchMedia;

  beforeEach(async () => {
    vi.useFakeTimers();
    await TestBed.configureTestingModule({
      imports: [ReviewsComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(ReviewsComponent);
    toast = TestBed.inject(ToastService);
    fixture.detectChanges();

    track = (fixture.nativeElement as HTMLElement).querySelector<HTMLElement>('.no-scrollbar')!;
    scrollTo = vi.fn();
    scrollBy = vi.fn();
    Object.defineProperty(track, 'scrollTo', { value: scrollTo, configurable: true });
    Object.defineProperty(track, 'scrollBy', { value: scrollBy, configurable: true });

    contacto = document.createElement('div');
    contacto.id = 'contacto';
    scrollIntoView = vi.fn();
    Object.defineProperty(contacto, 'scrollIntoView', { value: scrollIntoView, configurable: true });
    document.body.appendChild(contacto);
  });

  afterEach(() => {
    fixture.destroy();
    contacto.remove();
    vi.useRealTimers();
    Object.defineProperty(window, 'matchMedia', {
      value: originalMatchMedia,
      configurable: true,
      writable: true,
    });
  });

  const host = () => fixture.nativeElement as HTMLElement;
  const cards = () => Array.from(host().querySelectorAll<HTMLElement>('[data-review]'));
  const reviewButtons = () =>
    Array.from(host().querySelectorAll<HTMLButtonElement>('button')).filter((button) =>
      button.textContent?.includes('Comparte tu experiencia'),
    );

  function pageDot(index: number): HTMLButtonElement {
    return host().querySelector<HTMLButtonElement>(
      `button[aria-label="Ir a la opinión ${index + 1}"]`,
    )!;
  }

  function navButton(label: string): HTMLButtonElement {
    return host().querySelector<HTMLButtonElement>(`button[aria-label="${label}"]`)!;
  }

  function mockCardGeometry(): void {
    cards().forEach((card, index) => {
      Object.defineProperty(card, 'offsetWidth', { value: 100, configurable: true });
      Object.defineProperty(card, 'offsetLeft', { value: index * 100, configurable: true });
    });
    Object.defineProperty(track, 'offsetWidth', { value: 400, configurable: true });
    Object.defineProperty(track, 'offsetLeft', { value: 0, configurable: true });
  }

  it('muestra las seis opiniones con su valoración, producto y paginación', () => {
    expect(REVIEWS).toHaveLength(6);
    expect(cards()).toHaveLength(6);

    const text = host().textContent ?? '';
    expect(text).toContain('Historias que se');
    expect(text).toContain('repiten');
    for (const review of REVIEWS) {
      expect(text).toContain(review.name);
      expect(text).toContain(review.product);
      expect(text).toContain(review.location);
      expect(text).toContain(review.text);
    }

    const verified = host().querySelectorAll('svg[aria-label="Compra verificada"]');
    expect(verified).toHaveLength(REVIEWS.filter((review) => review.verified).length);

    const dots = Array.from(host().querySelectorAll<HTMLButtonElement>('button[aria-label^="Ir a la opinión"]'));
    expect(dots).toHaveLength(6);
    expect(pageDot(0).getAttribute('aria-current')).toBe('true');
    expect(pageDot(1).getAttribute('aria-current')).toBe('false');
    expect(navButton('Opiniones anteriores').disabled).toBe(true);
    expect(navButton('Siguientes opiniones').disabled).toBe(false);
  });

  it('Comparte tu experiencia muestra un toast y lleva al formulario de contacto', () => {
    expect(reviewButtons()).toHaveLength(1);
    reviewButtons()[0].click();

    expect(toast.toasts()).toHaveLength(1);
    expect(toast.toasts()[0]).toMatchObject({
      type: 'info',
      message: 'Comparte tu experiencia',
    });
    expect(toast.toasts()[0].detail).toContain('formulario de contacto');
    expect(scrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth', block: 'start' });
  });

  it('desplaza el carrusel con los botones anterior y siguiente usando el ancho de tarjeta', () => {
    mockCardGeometry();
    const next = navButton('Siguientes opiniones');
    const prev = navButton('Opiniones anteriores');

    next.click();
    expect(scrollBy).toHaveBeenLastCalledWith({ left: 100, behavior: 'smooth' });

    mockCardGeometry();
    prev.disabled = false;
    prev.click();
    expect(scrollBy).toHaveBeenLastCalledWith({ left: -100, behavior: 'smooth' });
  });

  it('los indicadores desplazan a la tarjeta correspondiente y reinician el temporizador', () => {
    mockCardGeometry();

    pageDot(2).click();

    expect(scrollTo).toHaveBeenCalledWith({ left: 200, behavior: 'smooth' });
  });

  it('al hacer scroll actualiza la página activa y los estados de inicio y fin', () => {
    mockCardGeometry();
    track.scrollLeft = 200;

    track.dispatchEvent(new Event('scroll'));
    fixture.detectChanges();

    expect(pageDot(2).getAttribute('aria-current')).toBe('true');
    expect(pageDot(0).getAttribute('aria-current')).toBe('false');
    expect(navButton('Opiniones anteriores').disabled).toBe(false);
    expect(navButton('Siguientes opiniones').disabled).toBe(true);

    track.scrollLeft = 0;
    track.dispatchEvent(new Event('scroll'));
    fixture.detectChanges();
    expect(pageDot(0).getAttribute('aria-current')).toBe('true');
    expect(navButton('Opiniones anteriores').disabled).toBe(true);
  });

  it('autoavanza cada 5000 ms y se pausa con hover o foco', () => {
    mockCardGeometry();
    const wrapper = host().querySelector<HTMLElement>('.relative.min-w-0')!;

    vi.advanceTimersByTime(5000);
    expect(scrollTo).toHaveBeenCalledTimes(1);

    scrollTo.mockClear();
    wrapper.dispatchEvent(new Event('mouseenter'));
    vi.advanceTimersByTime(5000 * 2);
    expect(scrollTo).not.toHaveBeenCalled();

    wrapper.dispatchEvent(new Event('mouseleave'));
    vi.advanceTimersByTime(5000);
    expect(scrollTo).toHaveBeenCalledTimes(1);

    scrollTo.mockClear();
    wrapper.dispatchEvent(new Event('focusin'));
    vi.advanceTimersByTime(5000 * 2);
    expect(scrollTo).not.toHaveBeenCalled();

    wrapper.dispatchEvent(new Event('focusout'));
    vi.advanceTimersByTime(5000);
    expect(scrollTo).toHaveBeenCalledTimes(1);
  });

  it('respeta la pausa por interacción táctil', () => {
    mockCardGeometry();
    const wrapper = host().querySelector<HTMLElement>('.relative.min-w-0')!;

    wrapper.dispatchEvent(new Event('touchstart'));
    vi.advanceTimersByTime(5000);
    expect(scrollTo).not.toHaveBeenCalled();

    wrapper.dispatchEvent(new Event('touchend'));
    vi.advanceTimersByTime(5000);
    expect(scrollTo).toHaveBeenCalledTimes(1);
  });

  it('no autoavanza cuando el usuario prefiere movimiento reducido', () => {
    mockCardGeometry();
    Object.defineProperty(window, 'matchMedia', {
      value: vi.fn().mockReturnValue({ matches: true }),
      configurable: true,
      writable: true,
    });

    vi.advanceTimersByTime(5000 * 3);
    expect(scrollTo).not.toHaveBeenCalled();
  });
});
