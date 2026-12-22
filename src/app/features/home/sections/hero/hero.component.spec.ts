import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HERO_SLIDES } from '../../../../core/data/products.data';
import { ShopStore } from '../../../../core/services/shop.store';
import { HeroComponent } from './hero.component';

describe('HeroComponent', () => {
  let fixture: ComponentFixture<HeroComponent>;
  let shop: ShopStore;
  const originalMatchMedia = window.matchMedia;

  beforeEach(async () => {
    vi.useFakeTimers();
    await TestBed.configureTestingModule({
      imports: [HeroComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(HeroComponent);
    shop = TestBed.inject(ShopStore);
    fixture.detectChanges();
  });

  afterEach(() => {
    fixture.destroy();
    vi.useRealTimers();
    document.body.style.overflow = '';
    Object.defineProperty(window, 'matchMedia', {
      value: originalMatchMedia,
      configurable: true,
      writable: true,
    });
  });

  function mockReducedMotion(reduce: boolean): void {
    Object.defineProperty(window, 'matchMedia', {
      value: vi.fn().mockReturnValue({ matches: reduce }),
      configurable: true,
      writable: true,
    });
  }

  const host = () => fixture.nativeElement as HTMLElement;
  const slides = () => Array.from(host().querySelectorAll<HTMLElement>('section > div[aria-hidden]'));

  function activeSlideIndex(): number {
    return slides().findIndex((slide) => slide.getAttribute('aria-hidden') === 'false');
  }

  function dot(index: number): HTMLButtonElement {
    return host().querySelector<HTMLButtonElement>(
      `button[aria-label="Ir a la diapositiva ${index + 1}"]`,
    )!;
  }

  it('muestra las tres diapositivas con la primera activa y el contador inicial', () => {
    expect(HERO_SLIDES).toHaveLength(3);
    expect(slides()).toHaveLength(3);
    expect(activeSlideIndex()).toBe(0);
    expect(dot(0).getAttribute('aria-current')).toBe('true');
    expect(dot(1).getAttribute('aria-current')).toBe('false');
    expect(host().querySelector('section')?.getAttribute('aria-roledescription')).toBe('carrusel');
    expect(host().textContent).toContain('01 / 03');

    const text = host().textContent ?? '';
    for (const slide of HERO_SLIDES) {
      expect(text).toContain(slide.eyebrow);
      expect(text).toContain(slide.title);
      expect(text).toContain(slide.highlight);
      expect(text).toContain(slide.cta);
      expect(text).toContain(slide.secondary);
    }

    const images = Array.from(host().querySelectorAll<HTMLImageElement>('img'));
    expect(images).toHaveLength(3);
    expect(images[0].loading).toBe('eager');
    expect(images[1].loading).toBe('lazy');
    expect(images[0].getAttribute('fetchpriority')).toBe('high');
  });

  it('avanza y retrocede con los controles, incluyendo el salto circular', () => {
    const prev = host().querySelector<HTMLButtonElement>('button[aria-label="Diapositiva anterior"]')!;
    const next = host().querySelector<HTMLButtonElement>('button[aria-label="Diapositiva siguiente"]')!;

    next.click();
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(1);
    expect(host().textContent).toContain('02 / 03');

    prev.click();
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(0);

    prev.click();
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(2);
    expect(host().textContent).toContain('03 / 03');

    next.click();
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(0);
  });

  it('cambia directamente de diapositiva con los indicadores', () => {
    dot(2).click();
    fixture.detectChanges();

    expect(activeSlideIndex()).toBe(2);
    expect(dot(2).getAttribute('aria-current')).toBe('true');
    expect(dot(0).getAttribute('aria-current')).toBe('false');
  });

  it('autoavanza cada 6500 ms', () => {
    expect(activeSlideIndex()).toBe(0);

    vi.advanceTimersByTime(6499);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(0);

    vi.advanceTimersByTime(1);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(1);

    vi.advanceTimersByTime(6500 * 2);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(0);
  });

  it('pausa el autoavance con hover y lo reanuda al salir', () => {
    const section = host().querySelector('section')!;
    section.dispatchEvent(new Event('mouseenter'));
    fixture.detectChanges();

    vi.advanceTimersByTime(6500 * 2);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(0);

    section.dispatchEvent(new Event('mouseleave'));
    fixture.detectChanges();

    vi.advanceTimersByTime(6500);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(1);
  });

  it('marca las diapositivas inactivas como inert y deja la activa enfocable', () => {
    const all = slides();
    expect(all[0].hasAttribute('inert')).toBe(false);
    expect(all[0].getAttribute('aria-hidden')).toBe('false');
    expect(all[1].hasAttribute('inert')).toBe(true);
    expect(all[1].getAttribute('aria-hidden')).toBe('true');
    expect(all[2].hasAttribute('inert')).toBe(true);

    dot(1).click();
    fixture.detectChanges();
    expect(slides()[0].hasAttribute('inert')).toBe(true);
    expect(slides()[1].hasAttribute('inert')).toBe(false);
  });

  it('pausa el autoavance con foco de teclado y lo reanuda al salir', () => {
    const section = host().querySelector('section')!;
    section.dispatchEvent(new Event('focusin'));
    fixture.detectChanges();

    vi.advanceTimersByTime(6500 * 2);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(0);

    section.dispatchEvent(new Event('focusout'));
    fixture.detectChanges();

    vi.advanceTimersByTime(6500);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(1);
  });

  it('no reanuda si sale el puntero pero el foco sigue dentro, ni al contrario', () => {
    const section = host().querySelector('section')!;

    section.dispatchEvent(new Event('mouseenter'));
    section.dispatchEvent(new Event('focusin'));
    fixture.detectChanges();

    section.dispatchEvent(new Event('mouseleave'));
    fixture.detectChanges();
    vi.advanceTimersByTime(6500 * 2);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(0);

    section.dispatchEvent(new Event('focusout'));
    fixture.detectChanges();
    vi.advanceTimersByTime(6500);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(1);

    section.dispatchEvent(new Event('focusin'));
    section.dispatchEvent(new Event('mouseenter'));
    fixture.detectChanges();
    section.dispatchEvent(new Event('focusout'));
    fixture.detectChanges();
    vi.advanceTimersByTime(6500 * 2);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(1);

    section.dispatchEvent(new Event('mouseleave'));
    fixture.detectChanges();
    vi.advanceTimersByTime(6500);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(2);
  });

  it('no autoavanza cuando el usuario prefiere movimiento reducido', () => {
    mockReducedMotion(true);

    vi.advanceTimersByTime(6500 * 3);
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(0);

    host().querySelector<HTMLButtonElement>('button[aria-label="Diapositiva siguiente"]')!.click();
    fixture.detectChanges();
    expect(activeSlideIndex()).toBe(1);
  });

  it('actualiza la categoría de la tienda al usar el CTA de la diapositiva activa', () => {
    const slideLinks = Array.from(host().querySelectorAll<HTMLAnchorElement>('a[href="#tienda"]'));
    expect(slideLinks).toHaveLength(3);

    slideLinks[0].addEventListener('click', (event) => event.preventDefault());
    slideLinks[0].click();
    fixture.detectChanges();
    expect(shop.category()).toBe('todos');

    slides()[1].querySelector<HTMLAnchorElement>('a[href="#tienda"]')!.addEventListener('click', (event) =>
      event.preventDefault(),
    );
    slides()[1].querySelector<HTMLAnchorElement>('a[href="#tienda"]')!.click();
    fixture.detectChanges();
    expect(shop.category()).toBe('mujer');
  });
});
