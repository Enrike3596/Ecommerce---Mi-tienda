import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PRODUCTS } from '../../core/data/products.data';
import { CartService } from '../../core/services/cart.service';
import { ShopStore } from '../../core/services/shop.store';
import { ToastService } from '../../core/services/toast.service';
import { CartDrawerComponent } from '../cart-drawer/cart-drawer.component';
import { ProductModalComponent } from './product-modal.component';

describe('ProductModalComponent', () => {
  let fixture: ComponentFixture<ProductModalComponent>;
  let shop: ShopStore;
  let cart: CartService;
  let toast: ToastService;

  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [ProductModalComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(ProductModalComponent);
    shop = TestBed.inject(ShopStore);
    cart = TestBed.inject(CartService);
    toast = TestBed.inject(ToastService);
    fixture.detectChanges();
  });

  afterEach(() => {
    document.body.style.overflow = '';
    localStorage.clear();
  });

  const host = () => fixture.nativeElement as HTMLElement;

  async function open(product = PRODUCTS[0]): Promise<void> {
    shop.openQuickView(product);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  function buttonByText(text: string): HTMLButtonElement {
    const button = Array.from(host().querySelectorAll('button')).find(
      (el) => el.textContent?.trim() === text,
    );
    if (!button) throw new Error(`No se encontró el botón "${text}"`);
    return button;
  }

  function colorButton(name: string): HTMLButtonElement {
    return host().querySelector<HTMLButtonElement>(`button[aria-label="Color ${name}"]`)!;
  }

  function quantity(): string {
    const minus = host().querySelector<HTMLButtonElement>(
      'button[aria-label="Quitar una unidad"]',
    )!;
    return minus.parentElement?.querySelector('span')?.textContent?.trim() ?? '';
  }

  it('no renderiza nada ni bloquea el scroll cuando está cerrado', () => {
    expect(host().querySelector('[role="dialog"]')).toBeNull();
    expect(document.body.style.overflow).toBe('');
  });

  it('muestra el detalle completo, bloquea el scroll y selecciona los primeros valores', async () => {
    await open(PRODUCTS[0]);
    const dialog = host().querySelector('[role="dialog"]')!;

    expect(dialog.getAttribute('aria-modal')).toBe('true');
    expect(dialog.getAttribute('aria-label')).toBe('Detalle de Camiseta Costa');
    expect(host().querySelector('h2')?.textContent?.trim()).toBe('Camiseta Costa');
    expect(document.body.style.overflow).toBe('hidden');

    const text = host().textContent ?? '';
    expect(text).toContain('$ 129.900');
    expect(text).toContain('$ 159.900');
    expect(text).toContain('Ahorras 19%');
    expect(text).toContain('124 opiniones verificadas');
    expect(text).toContain('100% algodón orgánico · 220 g');
    expect(text).toContain('Corte relajado unisex');
    expect(text).toContain('Envío gratis +$500k');

    expect(buttonByText('S').getAttribute('aria-pressed')).toBe('true');
    expect(buttonByText('M').getAttribute('aria-pressed')).toBe('false');
    expect(colorButton('Blanco').getAttribute('aria-pressed')).toBe('true');
    expect(colorButton('Negro').getAttribute('aria-pressed')).toBe('false');
    expect(quantity()).toBe('1');

    const mainImage = host().querySelector<HTMLImageElement>(
      'img[alt="Camiseta Costa"]',
    )!;
    expect(mainImage.getAttribute('src')).toBe(PRODUCTS[0].images[0]);
  });

  it('cambia la imagen activa desde las miniaturas', async () => {
    await open(PRODUCTS[0]);
    const thumbs = Array.from(
      host().querySelectorAll<HTMLButtonElement>('button[aria-label^="Ver imagen"]'),
    );
    expect(thumbs).toHaveLength(3);

    thumbs[1].click();
    fixture.detectChanges();

    const mainImage = host().querySelector<HTMLImageElement>(
      'img[alt="Camiseta Costa"]',
    )!;
    expect(mainImage.getAttribute('src')).toBe(PRODUCTS[0].images[1]);
    expect(thumbs[1].className).toContain('border-ocean-500');
    expect(thumbs[0].className).not.toContain('border-ocean-500');
  });

  it('permite elegir color y talla actualizando aria-pressed', async () => {
    await open(PRODUCTS[0]);

    colorButton('Negro').click();
    buttonByText('XL').click();
    fixture.detectChanges();

    expect(colorButton('Negro').getAttribute('aria-pressed')).toBe('true');
    expect(colorButton('Blanco').getAttribute('aria-pressed')).toBe('false');
    expect(buttonByText('XL').getAttribute('aria-pressed')).toBe('true');
    expect(buttonByText('S').getAttribute('aria-pressed')).toBe('false');
    expect(host().textContent).toContain('Negro');
  });

  it('controla la cantidad entre 1 y 10', async () => {
    await open(PRODUCTS[0]);
    const plus = host().querySelector<HTMLButtonElement>('button[aria-label="Añadir una unidad"]')!;
    const minus = host().querySelector<HTMLButtonElement>('button[aria-label="Quitar una unidad"]')!;

    minus.click();
    fixture.detectChanges();
    expect(quantity()).toBe('1');

    plus.click();
    plus.click();
    fixture.detectChanges();
    expect(quantity()).toBe('3');

    for (let i = 0; i < 20; i++) plus.click();
    fixture.detectChanges();
    expect(quantity()).toBe('10');

    for (let i = 0; i < 20; i++) minus.click();
    fixture.detectChanges();
    expect(quantity()).toBe('1');
  });

  it('muestra la guía de tallas mediante toast informativo', async () => {
    await open(PRODUCTS[0]);
    buttonByText('Guía de tallas').click();

    expect(toast.toasts()).toHaveLength(1);
    expect(toast.toasts()[0]).toMatchObject({
      type: 'info',
      message: 'Guía de tallas',
    });
    expect(toast.toasts()[0].detail).toContain('talla ideal');
  });

  it('agrega al carrito con las opciones elegidas, cierra el modal y abre el drawer', async () => {
    await open(PRODUCTS[0]);
    colorButton('Negro').click();
    buttonByText('XL').click();
    const plus = host().querySelector<HTMLButtonElement>('button[aria-label="Añadir una unidad"]')!;
    plus.click();
    fixture.detectChanges();

    buttonByText('Agregar al carrito').click();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(cart.items()).toHaveLength(1);
    expect(cart.items()[0]).toMatchObject({
      key: 'camiseta-costa__XL__Negro',
      size: 'XL',
      color: 'Negro',
      quantity: 2,
    });
    expect(toast.toasts()[0]).toMatchObject({
      type: 'success',
      message: 'Camiseta Costa añadido al carrito',
      detail: 'Talla XL · Negro · 2 unidad(es)',
    });
    expect(shop.selectedProduct()).toBeNull();
    expect(cart.isOpen()).toBe(true);
    expect(host().querySelector('[role="dialog"]')).toBeNull();
    expect(document.body.style.overflow).toBe('');
  });

  it('mantiene el scroll bloqueado al pasar de la vista rápida al carrito', async () => {
    const drawerFixture = TestBed.createComponent(CartDrawerComponent);
    drawerFixture.detectChanges();
    await drawerFixture.whenStable();

    try {
      await open(PRODUCTS[0]);
      expect(document.body.style.overflow).toBe('hidden');

      buttonByText('Agregar al carrito').click();
      fixture.detectChanges();
      drawerFixture.detectChanges();
      await fixture.whenStable();
      drawerFixture.detectChanges();

      expect(cart.isOpen()).toBe(true);
      expect(document.body.style.overflow).toBe('hidden');

      cart.close();
      drawerFixture.detectChanges();
      await drawerFixture.whenStable();
      expect(document.body.style.overflow).toBe('');
    } finally {
      drawerFixture.destroy();
    }
  });

  it('contiene el foco dentro del diálogo mientras está abierto', async () => {
    await open(PRODUCTS[0]);
    expect(host().contains(document.activeElement)).toBe(true);
  });

  it('cierra con Escape, con el botón de cierre y con clic en el fondo, pero no en el contenido', async () => {
    await open(PRODUCTS[0]);
    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();
    expect(shop.selectedProduct()).toBeNull();

    await open(PRODUCTS[0]);
    host().querySelector<HTMLButtonElement>('button[aria-label="Cerrar detalle"]')!.click();
    fixture.detectChanges();
    expect(shop.selectedProduct()).toBeNull();

    await open(PRODUCTS[0]);
    host().querySelector('h2')!.click();
    fixture.detectChanges();
    expect(shop.selectedProduct()).toBe(PRODUCTS[0]);

    host().querySelector<HTMLElement>('[role="dialog"]')!.click();
    fixture.detectChanges();
    expect(shop.selectedProduct()).toBeNull();
  });

  it('reinicia selección y cantidad al abrir otro producto', async () => {
    await open(PRODUCTS[0]);
    colorButton('Negro').click();
    buttonByText('XL').click();
    host().querySelector<HTMLButtonElement>('button[aria-label="Añadir una unidad"]')!.click();
    fixture.detectChanges();
    expect(quantity()).toBe('2');

    shop.closeQuickView();
    fixture.detectChanges();
    await open(PRODUCTS[1]); // Camiseta Marea: primera talla XS, primer color Blanco

    expect(buttonByText('XS').getAttribute('aria-pressed')).toBe('true');
    expect(colorButton('Blanco').getAttribute('aria-pressed')).toBe('true');
    expect(quantity()).toBe('1');
    const mainImage = host().querySelector<HTMLImageElement>(
      'img[alt="Camiseta Marea"]',
    )!;
    expect(mainImage.getAttribute('src')).toBe(PRODUCTS[1].images[0]);
  });

  it('no muestra descuento cuando el producto no tiene precio anterior', async () => {
    await open(PRODUCTS[1]);

    const text = host().textContent ?? '';
    expect(text).toContain('$ 139.900');
    expect(text).not.toContain('Ahorras');
    expect(text).not.toContain('$ 0');
  });

  it('omite el bloque de precio anterior si compareAt no existe', async () => {
    await open(PRODUCTS[4]); // Abrigo Norte: sin compareAt
    const text = host().textContent ?? '';
    expect(text).toContain('$ 529.900');
    expect(text).not.toContain('Ahorras');
  });
});
