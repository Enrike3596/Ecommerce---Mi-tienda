import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PRODUCTS } from '../../core/data/products.data';
import { Product } from '../../core/models/product.model';
import { CartService } from '../../core/services/cart.service';
import { CartDrawerComponent } from './cart-drawer.component';

describe('CartDrawerComponent', () => {
  let fixture: ComponentFixture<CartDrawerComponent>;
  let cart: CartService;

  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [CartDrawerComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(CartDrawerComponent);
    cart = TestBed.inject(CartService);
    fixture.detectChanges();
  });

  afterEach(() => {
    document.body.style.overflow = '';
    document.getElementById('tienda')?.remove();
    localStorage.clear();
  });

  const host = () => fixture.nativeElement as HTMLElement;
  const wrapper = () => host().firstElementChild as HTMLElement;

  function openWith(product = PRODUCTS[0], quantity = 1, size = 'S', color = 'Blanco'): void {
    cart.add(product, size, color, quantity);
    cart.open();
    fixture.detectChanges();
  }

  function buttonByText(text: string): HTMLButtonElement {
    const button = Array.from(host().querySelectorAll('button')).find(
      (el) => el.textContent?.trim() === text,
    );
    if (!button) throw new Error(`No se encontró el botón "${text}"`);
    return button;
  }

  it('inicia cerrado, oculto para accesibilidad e inerte', () => {
    expect(wrapper().getAttribute('aria-hidden')).toBe('true');
    expect(wrapper().hasAttribute('inert')).toBe(true);
    expect(wrapper().className).toContain('pointer-events-none');
    expect(wrapper().className).toContain('opacity-0');
    expect(host().querySelector('aside')?.className).toContain('translate-x-full');
    expect(host().querySelector('aside')?.getAttribute('aria-modal')).toBe('true');
    expect(host().textContent).toContain('Tu carrito está vacío');
    expect(document.body.style.overflow).toBe('');
  });

  it('al abrirse bloquea el scroll, se hace visible y muestra el conteo en singular', () => {
    openWith();

    expect(wrapper().getAttribute('aria-hidden')).toBeNull();
    expect(wrapper().hasAttribute('inert')).toBe(false);
    expect(wrapper().className).not.toContain('pointer-events-none');
    expect(wrapper().className).not.toContain('opacity-0');
    expect(host().querySelector('aside')?.className).not.toContain('translate-x-full');
    expect(document.body.style.overflow).toBe('hidden');
    expect(host().textContent).toContain('Tu carrito');
    expect(host().textContent).toContain('1 artículo');
  });

  it('mueve el foco dentro del drawer al abrir y lo restaura al cerrar', async () => {
    const opener = document.createElement('button');
    opener.textContent = 'Abrir';
    document.body.appendChild(opener);
    opener.focus();

    try {
      openWith();
      await fixture.whenStable();
      fixture.detectChanges();
      expect(wrapper().contains(document.activeElement)).toBe(true);

      cart.close();
      fixture.detectChanges();
      await fixture.whenStable();
      expect(document.activeElement).toBe(opener);
    } finally {
      opener.remove();
    }
  });

  it('muestra ítem, cantidades, progreso, envío y total bajo el umbral', () => {
    openWith(PRODUCTS[0], 1, 'S', 'Blanco');

    const text = host().textContent ?? '';
    expect(text).toContain('Camiseta Costa');
    expect(text).toContain('S · Blanco');
    expect(text).toContain('$ 129.900');
    expect(text).toContain('Te faltan $ 370.100 para el 10% de descuento');
    expect(text).toContain('26%');
    expect(text).toContain('Subtotal');
    expect(text).toContain('$ 15.000');
    expect(text).toContain('Total');
    expect(text).toContain('$ 144.900');
    expect(text).not.toContain('Descuento 10%');
  });

  it('incrementa y decrementa cantidades actualizando totales y conteo plural', () => {
    openWith();

    host().querySelector<HTMLButtonElement>('button[aria-label="Añadir una unidad"]')!.click();
    fixture.detectChanges();

    let text = host().textContent ?? '';
    expect(cart.items()[0].quantity).toBe(2);
    expect(text).toContain('2 artículos');
    expect(text).toContain('$ 259.800');
    expect(text).toContain('$ 274.800');
    expect(text).toContain('Te faltan $ 240.200 para el 10% de descuento');
    expect(text).toContain('52%');

    host().querySelector<HTMLButtonElement>('button[aria-label="Quitar una unidad"]')!.click();
    fixture.detectChanges();

    text = host().textContent ?? '';
    expect(cart.items()[0].quantity).toBe(1);
    expect(text).toContain('1 artículo');
    expect(text).toContain('$ 144.900');
  });

  it('al quitar la última unidad vuelve al estado vacío', () => {
    openWith();

    host().querySelector<HTMLButtonElement>('button[aria-label="Quitar una unidad"]')!.click();
    fixture.detectChanges();

    expect(cart.items()).toEqual([]);
    expect(host().textContent).toContain('Tu carrito está vacío');
    expect(host().textContent).toContain('0 artículos');
    expect(host().textContent).not.toContain('Finalizar compra');
  });

  it('permite eliminar una línea completa', () => {
    cart.add(PRODUCTS[0], 'S', 'Blanco');
    cart.add(PRODUCTS[1], 'XS', 'Azul marea');
    cart.open();
    fixture.detectChanges();

    host()
      .querySelector<HTMLButtonElement>('button[aria-label="Quitar Camiseta Costa del carrito"]')!
      .click();
    fixture.detectChanges();

    expect(cart.items()).toHaveLength(1);
    expect(cart.items()[0].name).toBe('Camiseta Marea');
    expect(host().textContent).toContain('Camiseta Marea');
    expect(host().textContent).not.toContain('Camiseta Costa');
  });

  it('aplica descuento del 10% y envío gratis al alcanzar el umbral', () => {
    const thresholdProduct: Product = { ...PRODUCTS[0], price: 500000 };
    openWith(thresholdProduct);

    const text = host().textContent ?? '';
    expect(text).toContain('¡Tienes 10% de descuento y envío gratis!');
    expect(text).toContain('100%');
    expect(text).toContain('Descuento 10%');
    expect(text).toContain('−$ 50.000');
    expect(text).toContain('Gratis');
    expect(text).toContain('$ 450.000');
    expect(text).not.toContain('Te faltan');
    expect(text).not.toContain('15.000');
  });

  it('el botón Finalizar compra abre checkout y cierra el drawer manteniendo el scroll bloqueado', () => {
    openWith();

    buttonByText('Finalizar compra').click();
    fixture.detectChanges();

    expect(cart.checkoutOpen()).toBe(true);
    expect(cart.isOpen()).toBe(false);
    expect(wrapper().getAttribute('aria-hidden')).toBe('true');
    expect(document.body.style.overflow).toBe('hidden');
  });

  it('Seguir comprando cierra el drawer y hace scroll al catálogo', () => {
    const tienda = document.createElement('div');
    tienda.id = 'tienda';
    const scrollIntoView = vi.fn();
    Object.defineProperty(tienda, 'scrollIntoView', { value: scrollIntoView, configurable: true });
    document.body.appendChild(tienda);

    openWith();
    buttonByText('Seguir comprando').click();
    fixture.detectChanges();

    expect(cart.isOpen()).toBe(false);
    expect(document.body.style.overflow).toBe('');
    expect(scrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth', block: 'start' });
  });

  it('Explorar la colección en el estado vacío cierra el drawer y hace scroll', () => {
    const tienda = document.createElement('div');
    tienda.id = 'tienda';
    const scrollIntoView = vi.fn();
    Object.defineProperty(tienda, 'scrollIntoView', { value: scrollIntoView, configurable: true });
    document.body.appendChild(tienda);

    cart.open();
    fixture.detectChanges();
    buttonByText('Explorar la colección').click();
    fixture.detectChanges();

    expect(cart.isOpen()).toBe(false);
    expect(scrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth', block: 'start' });
  });

  it('cierra con Escape y con clic en el fondo', () => {
    openWith();
    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();
    expect(cart.isOpen()).toBe(false);

    openWith();
    host().querySelector<HTMLElement>('.absolute.inset-0')!.click();
    fixture.detectChanges();
    expect(cart.isOpen()).toBe(false);
  });
});
