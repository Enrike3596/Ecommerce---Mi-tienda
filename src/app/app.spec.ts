import { DeferBlockState, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { PRODUCTS } from './core/data/products.data';
import { CartService } from './core/services/cart.service';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  afterEach(() => {
    localStorage.clear();
    document.documentElement.classList.remove('dark');
    document.documentElement.style.colorScheme = '';
    document.body.style.overflow = '';
    Object.defineProperty(window, 'scrollY', { value: 0, configurable: true, writable: true });
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('renderiza el shell accesible con header, main, footer, capas superpuestas y WhatsApp', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const host = fixture.nativeElement as HTMLElement;

    const skipLink = host.querySelector<HTMLAnchorElement>('a[href="#contenido"]');
    expect(skipLink?.textContent?.trim()).toBe('Saltar al contenido');
    expect(host.querySelector('main#contenido router-outlet')).toBeTruthy();
    expect(host.querySelector('app-header')).toBeTruthy();
    expect(host.querySelector('app-footer')).toBeTruthy();
    expect(host.querySelector('app-cart-drawer')).toBeTruthy();
    expect(host.querySelector('app-checkout-modal')).toBeNull();
    expect(host.querySelector('app-product-modal')).toBeTruthy();
    expect(host.querySelector('app-toast')).toBeTruthy();

    const whatsapp = host.querySelector<HTMLAnchorElement>('a[aria-label="Escríbenos por WhatsApp"]');
    expect(whatsapp?.getAttribute('href')).toBe(
      'https://wa.me/573001234567?text=Hola%20MAREA%20Atelier%2C%20quiero%20asesor%C3%ADa%20con%20mi%20compra.',
    );
    expect(whatsapp?.getAttribute('target')).toBe('_blank');
    expect(whatsapp?.getAttribute('rel')).toBe('noopener noreferrer');
    expect(host.querySelector('button[aria-label="Volver arriba"]')).toBeNull();

    fixture.destroy();
  });

  it('carga el checkout de forma diferida la primera vez que se abre', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const host = fixture.nativeElement as HTMLElement;
    const cart = TestBed.inject(CartService);

    expect(host.querySelector('app-checkout-modal')).toBeNull();

    cart.add(PRODUCTS[0], 'S', 'Blanco', 1);
    cart.openCheckout();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(host.querySelector('app-checkout-modal')).toBeTruthy();

    cart.closeCheckout();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    expect(host.querySelector('app-checkout-modal')).toBeTruthy();
    fixture.destroy();
  });

  it('muestra estado de carga del checkout como capa modal y permite cancelar con Escape', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const host = fixture.nativeElement as HTMLElement;
    const cart = TestBed.inject(CartService);

    for (const block of await fixture.getDeferBlocks()) {
      await block.render(DeferBlockState.Loading);
    }

    cart.add(PRODUCTS[0], 'S', 'Blanco', 1);
    cart.openCheckout();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const dialog = host.querySelector<HTMLElement>('.defer-overlay');
    const status = dialog?.querySelector<HTMLElement>('[role="status"]');
    expect(dialog?.getAttribute('role')).toBe('dialog');
    expect(dialog?.getAttribute('aria-modal')).toBe('true');
    expect(dialog?.getAttribute('aria-label')).toBe('Cargando checkout');
    expect(status?.textContent).toContain('Cargando checkout…');
    expect(host.querySelector('app-checkout-modal')).toBeNull();
    expect(document.body.style.overflow).toBe('hidden');

    const cancel = dialog!.querySelector<HTMLButtonElement>('button')!;
    expect(document.activeElement).toBe(cancel);

    cancel.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(cart.checkoutOpen()).toBe(false);
    expect(host.querySelector('.defer-overlay')).toBeNull();
    expect(host.querySelector('app-checkout-modal')).toBeNull();
    expect(document.body.style.overflow).toBe('');
    fixture.destroy();
  });

  it('muestra estado de error del checkout como capa modal y vuelve al carrito', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const host = fixture.nativeElement as HTMLElement;
    const cart = TestBed.inject(CartService);

    for (const block of await fixture.getDeferBlocks()) {
      await block.render(DeferBlockState.Error);
    }

    cart.add(PRODUCTS[0], 'S', 'Blanco', 1);
    cart.openCheckout();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const dialog = host.querySelector<HTMLElement>('.defer-overlay');
    const alert = dialog?.querySelector<HTMLElement>('[role="alert"]');
    expect(dialog?.getAttribute('role')).toBe('dialog');
    expect(dialog?.getAttribute('aria-modal')).toBe('true');
    expect(dialog?.getAttribute('aria-label')).toBe('Error de checkout');
    expect(alert?.textContent).toContain('No pudimos cargar el checkout.');
    expect(alert?.textContent).toContain('Recarga la página.');
    expect(host.querySelector('app-checkout-modal')).toBeNull();

    const back = Array.from(dialog!.querySelectorAll('button')).find(
      (button) => button.textContent?.trim() === 'Volver al carrito',
    )!;
    expect(document.activeElement).toBe(back);

    const tab = new KeyboardEvent('keydown', { key: 'Tab', bubbles: true, cancelable: true });
    back.dispatchEvent(tab);
    expect(tab.defaultPrevented).toBe(true);
    expect(document.activeElement).toBe(back);

    back.click();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(cart.checkoutOpen()).toBe(false);
    expect(cart.isOpen()).toBe(true);
    expect(host.querySelector('.defer-overlay')).toBeNull();
    expect(document.body.style.overflow).toBe('hidden');

    cart.close();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    expect(document.body.style.overflow).toBe('');
    fixture.destroy();
  });

  it('muestra el botón Volver arriba al superar 700 px de scroll y vuelve al inicio', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const host = fixture.nativeElement as HTMLElement;
    const scrollTo = vi.spyOn(window, 'scrollTo').mockImplementation(() => undefined);

    try {
      Object.defineProperty(window, 'scrollY', { value: 700, configurable: true, writable: true });
      window.dispatchEvent(new Event('scroll'));
      fixture.detectChanges();
      expect(host.querySelector('button[aria-label="Volver arriba"]')).toBeNull();

      Object.defineProperty(window, 'scrollY', { value: 701, configurable: true, writable: true });
      window.dispatchEvent(new Event('scroll'));
      fixture.detectChanges();
      const button = host.querySelector<HTMLButtonElement>('button[aria-label="Volver arriba"]');
      expect(button).toBeTruthy();

      button!.click();
      expect(scrollTo).toHaveBeenCalledWith({ top: 0, behavior: 'smooth' });

      Object.defineProperty(window, 'scrollY', { value: 0, configurable: true, writable: true });
      window.dispatchEvent(new Event('scroll'));
      fixture.detectChanges();
      expect(host.querySelector('button[aria-label="Volver arriba"]')).toBeNull();
    } finally {
      scrollTo.mockRestore();
      fixture.destroy();
    }
  });
});
