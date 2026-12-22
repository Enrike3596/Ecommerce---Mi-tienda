import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PRODUCTS } from '../../core/data/products.data';
import { CartService } from '../../core/services/cart.service';
import { ShopStore } from '../../core/services/shop.store';
import { ToastService } from '../../core/services/toast.service';
import { ProductCardComponent } from './product-card.component';

describe('ProductCardComponent', () => {
  let fixture: ComponentFixture<ProductCardComponent>;
  let cart: CartService;
  let shop: ShopStore;
  let toast: ToastService;

  function create(product = PRODUCTS[0]): void {
    TestBed.configureTestingModule({ imports: [ProductCardComponent] });
    fixture = TestBed.createComponent(ProductCardComponent);
    cart = TestBed.inject(CartService);
    shop = TestBed.inject(ShopStore);
    toast = TestBed.inject(ToastService);
    fixture.componentRef.setInput('product', product);
    fixture.detectChanges();
  }

  const host = () => fixture.nativeElement as HTMLElement;

  beforeEach(() => {
    localStorage.clear();
  });

  afterEach(() => {
    localStorage.clear();
    vi.useRealTimers();
  });

  it('muestra nombre, categoría, precio, precio anterior, descuento y badge', () => {
    create(PRODUCTS[0]);

    const text = host().textContent ?? '';
    expect(text).toContain('Camiseta Costa');
    expect(text).toContain('Hombre');
    expect(text).toContain('$ 129.900');
    expect(text).toContain('$ 159.900');
    expect(text).toContain('-19%');
    expect(text).toContain('Best seller');
  });

  it('muestra un badge de descuento coherente con el porcentaje calculado', () => {
    create(PRODUCTS[3]); // Chaqueta Viento: 459.900 sobre 529.900
    const text = host().textContent ?? '';
    expect(text).toContain('$ 459.900');
    expect(text).toContain('$ 529.900');
    expect(text).toContain('-13%');
    expect(text).not.toContain('-15%');
  });

  it('renderiza tres imágenes y las muestras de color del producto', () => {
    create(PRODUCTS[0]);

    const images = Array.from(host().querySelectorAll<HTMLImageElement>('article img'));
    expect(images).toHaveLength(3);
    expect(images[0].loading).toBe('eager');
    expect(images[1].loading).toBe('lazy');

    const swatches = Array.from(host().querySelectorAll('span[title]'));
    expect(swatches.map((s) => s.getAttribute('title'))).toEqual(['Blanco', 'Arena', 'Negro']);
  });

  it('muestra el precio de comparación solo cuando existe', () => {
    create(PRODUCTS[1]); // Camiseta Marea: sin compareAt ni badge, isNew
    const text = host().textContent ?? '';
    expect(text).toContain('$ 139.900');
    expect(host().querySelector('.line-through')).toBeNull();
    expect(text).not.toContain('-0%');
  });

  it('muestra la etiqueta Nuevo una sola vez aunque el producto no tenga badge', () => {
    create(PRODUCTS[1]);
    const nuevos = Array.from(host().querySelectorAll('span')).filter(
      (el) => el.textContent?.trim() === 'Nuevo',
    );
    expect(nuevos).toHaveLength(1);
  });

  it('no duplica Nuevo cuando el badge del producto ya es Nuevo', () => {
    create(PRODUCTS[12]); // Bolso Marea: badge 'Nuevo' e isNew true
    const nuevos = Array.from(host().querySelectorAll('span')).filter(
      (el) => el.textContent?.trim() === 'Nuevo',
    );
    expect(nuevos).toHaveLength(1);
  });

  it('agrega al carrito con primera talla y color, muestra toast y estado Añadido', () => {
    vi.useFakeTimers();
    create(PRODUCTS[0]);
    const product = PRODUCTS[0];

    const addButton = host().querySelector<HTMLButtonElement>(
      'button[aria-label="Agregar Camiseta Costa al carrito"]',
    )!;
    addButton.click();
    fixture.detectChanges();

    expect(cart.items()).toHaveLength(1);
    expect(cart.items()[0]).toMatchObject({
      key: `${product.id}__${product.sizes[0]}__${product.colors[0].name}`,
      productId: product.id,
      size: product.sizes[0],
      color: product.colors[0].name,
      quantity: 1,
    });
    expect(toast.toasts()).toHaveLength(1);
    expect(toast.toasts()[0]).toMatchObject({
      type: 'success',
      message: 'Camiseta Costa añadido al carrito',
      detail: 'Talla S · Blanco',
    });
    expect(addButton.textContent).toContain('Añadido');
    expect(addButton.className).toContain('bg-emerald-500');

    vi.advanceTimersByTime(1800);
    fixture.detectChanges();

    expect(addButton.textContent).toContain('Agregar');
    expect(addButton.className).not.toContain('bg-emerald-500');
  });

  it('abre la vista rápida del producto', () => {
    create(PRODUCTS[0]);

    const quickButton = Array.from(host().querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Vista rápida'),
    )!;
    quickButton.click();

    expect(shop.selectedProduct()).toBe(PRODUCTS[0]);
  });

  it('abre la vista rápida al pulsar el título del producto', () => {
    create(PRODUCTS[0]);

    const titleButton = Array.from(host().querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Camiseta Costa'),
    )!;
    titleButton.click();

    expect(shop.selectedProduct()).toBe(PRODUCTS[0]);
  });
});
