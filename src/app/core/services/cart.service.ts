import { computed, Injectable, signal } from '@angular/core';
import { CartItem, Product } from '../models/product.model';

const STORAGE_KEY = 'marea-cart';
export const FREE_SHIPPING_THRESHOLD = 250000;

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly _items = signal<CartItem[]>(this.restore());
  readonly items = this._items.asReadonly();
  readonly isOpen = signal(false);

  readonly count = computed(() =>
    this._items().reduce((total, item) => total + item.quantity, 0),
  );

  readonly subtotal = computed(() =>
    this._items().reduce((total, item) => total + item.price * item.quantity, 0),
  );

  readonly remainingForFreeShipping = computed(() =>
    Math.max(0, FREE_SHIPPING_THRESHOLD - this.subtotal()),
  );

  readonly shippingProgress = computed(() =>
    Math.min(100, (this.subtotal() / FREE_SHIPPING_THRESHOLD) * 100),
  );

  add(product: Product, size: string, color: string, quantity = 1): void {
    const key = `${product.id}__${size}__${color}`;
    const existing = this._items().find((item) => item.key === key);

    if (existing) {
      this._items.update((items) =>
        items.map((item) =>
          item.key === key
            ? { ...item, quantity: Math.min(99, item.quantity + quantity) }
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
        quantity,
      };
      this._items.update((items) => [...items, newItem]);
    }

    this.persist();
  }

  increase(key: string): void {
    this._items.update((items) =>
      items.map((item) =>
        item.key === key ? { ...item, quantity: Math.min(99, item.quantity + 1) } : item,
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

      return parsed.filter(
        (item): item is CartItem =>
          !!item &&
          typeof item === 'object' &&
          typeof (item as CartItem).key === 'string' &&
          typeof (item as CartItem).price === 'number' &&
          typeof (item as CartItem).quantity === 'number' &&
          (item as CartItem).quantity > 0,
      );
    } catch {
      return [];
    }
  }
}
