import { computed, Injectable, signal } from '@angular/core';
import { CartItem, CategoryId, Product } from '../models/product.model';

const STORAGE_KEY = 'marea-cart';
const MIN_QUANTITY = 1;
const MAX_QUANTITY = 99;
const CATEGORY_IDS: readonly CategoryId[] = [
  'mujer',
  'hombre',
  'abrigos',
  'calzado',
  'accesorios',
];

/** Compra mínima para obtener descuento y envío gratis. */
export const DISCOUNT_THRESHOLD = 500000;
/** Porcentaje de descuento aplicado sobre el subtotal. */
export const DISCOUNT_RATE = 0.1;
/** Costo de envío cuando no se alcanza la compra mínima. */
export const SHIPPING_COST = 15000;

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly _items = signal<CartItem[]>(this.restore());
  readonly items = this._items.asReadonly();
  readonly isOpen = signal(false);
  readonly checkoutOpen = signal(false);

  readonly count = computed(() =>
    this._items().reduce((total, item) => total + item.quantity, 0),
  );

  readonly subtotal = computed(() =>
    this._items().reduce((total, item) => total + item.price * item.quantity, 0),
  );

  readonly hasDiscount = computed(() => this.subtotal() >= DISCOUNT_THRESHOLD);

  readonly discount = computed(() =>
    this.hasDiscount() ? Math.round(this.subtotal() * DISCOUNT_RATE) : 0,
  );

  readonly shipping = computed(() => {
    if (!this._items().length) return 0;
    return this.hasDiscount() ? 0 : SHIPPING_COST;
  });

  readonly total = computed(() =>
    Math.max(0, this.subtotal() - this.discount() + this.shipping()),
  );

  readonly remainingForDiscount = computed(() =>
    Math.max(0, DISCOUNT_THRESHOLD - this.subtotal()),
  );

  readonly discountProgress = computed(() =>
    Math.min(100, (this.subtotal() / DISCOUNT_THRESHOLD) * 100),
  );

  add(product: Product, size: string, color: string, quantity = 1): void {
    const amount = this.normalizeQuantity(quantity);
    if (amount === null) return;

    const key = `${product.id}__${size}__${color}`;
    const existing = this._items().find((item) => item.key === key);

    if (existing) {
      this._items.update((items) =>
        items.map((item) =>
          item.key === key
            ? { ...item, quantity: Math.min(MAX_QUANTITY, item.quantity + amount) }
            : item,
        ),
      );
    } else {
      const newItem: CartItem = {
        key,
        productId: product.id,
        name: product.name,
        category: product.category,
        price: product.price,
        image: product.images[0],
        size,
        color,
        quantity: amount,
      };
      this._items.update((items) => [...items, newItem]);
    }

    this.persist();
  }

  increase(key: string): void {
    this._items.update((items) =>
      items.map((item) =>
        item.key === key
          ? { ...item, quantity: Math.min(MAX_QUANTITY, item.quantity + 1) }
          : item,
      ),
    );
    this.persist();
  }

  decrease(key: string): void {
    this._items.update((items) =>
      items
        .map((item) =>
          item.key === key ? { ...item, quantity: item.quantity - 1 } : item,
        )
        .filter((item) => item.quantity > 0),
    );
    this.persist();
  }

  remove(key: string): void {
    this._items.update((items) => items.filter((item) => item.key !== key));
    this.persist();
  }

  clear(): void {
    this._items.set([]);
    this.persist();
  }

  open(): void {
    this.isOpen.set(true);
  }

  close(): void {
    this.isOpen.set(false);
  }

  toggle(): void {
    this.isOpen.update((open) => !open);
  }

  /** Abre el modal de finalización de compra si hay productos en el carrito. */
  openCheckout(): void {
    if (!this._items().length) return;
    this.isOpen.set(false);
    this.checkoutOpen.set(true);
  }

  closeCheckout(): void {
    this.checkoutOpen.set(false);
  }

  private persist(): void {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(this._items()));
    } catch {
      /* almacenamiento no disponible */
    }
  }

  private restore(): CartItem[] {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return [];
      const parsed: unknown = JSON.parse(raw);
      if (!Array.isArray(parsed)) return [];

      return parsed.filter((item): item is CartItem => this.isCartItem(item));
    } catch {
      return [];
    }
  }

  private normalizeQuantity(quantity: number): number | null {
    if (!Number.isFinite(quantity)) return null;
    const amount = Math.floor(quantity);
    if (amount < MIN_QUANTITY) return null;
    return Math.min(MAX_QUANTITY, amount);
  }

  private isCartItem(value: unknown): value is CartItem {
    if (!value || typeof value !== 'object' || Array.isArray(value)) return false;
    const item = value as Record<string, unknown>;

    return (
      this.isNonEmptyString(item['key']) &&
      this.isNonEmptyString(item['productId']) &&
      this.isNonEmptyString(item['name']) &&
      typeof item['category'] === 'string' &&
      CATEGORY_IDS.includes(item['category'] as CategoryId) &&
      typeof item['price'] === 'number' &&
      Number.isFinite(item['price']) &&
      item['price'] >= 0 &&
      this.isNonEmptyString(item['image']) &&
      this.isNonEmptyString(item['size']) &&
      this.isNonEmptyString(item['color']) &&
      typeof item['quantity'] === 'number' &&
      Number.isInteger(item['quantity']) &&
      item['quantity'] >= MIN_QUANTITY &&
      item['quantity'] <= MAX_QUANTITY
    );
  }

  private isNonEmptyString(value: unknown): value is string {
    return typeof value === 'string' && value.trim().length > 0;
  }
}
