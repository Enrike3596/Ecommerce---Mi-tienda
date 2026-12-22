import { Component, computed, inject, input, signal } from '@angular/core';
import { Product } from '../../core/models/product.model';
import { CartService } from '../../core/services/cart.service';
import { ProductService } from '../../core/services/product.service';
import { ShopStore } from '../../core/services/shop.store';
import { ToastService } from '../../core/services/toast.service';
import { discountPercent, formatPrice } from '../../core/utils/format';

@Component({
  selector: 'app-product-card',
  templateUrl: './product-card.component.html',
})
export class ProductCardComponent {
  readonly product = input.required<Product>();

  private readonly cart = inject(CartService);
  private readonly toast = inject(ToastService);
  private readonly shop = inject(ShopStore);
  private readonly products = inject(ProductService);

  protected readonly added = signal(false);
  protected readonly formatPrice = formatPrice;

  protected readonly price = computed(() => formatPrice(this.product().price));
  protected readonly compareAt = computed(() => {
    const compare = this.product().compareAt;
    return compare ? formatPrice(compare) : null;
  });
  protected readonly categoryLabel = computed(() =>
    this.products.categoryLabel(this.product().category),
  );
  protected readonly discount = computed(() =>
    discountPercent(this.product().price, this.product().compareAt),
  );

  protected badgeClass(): string {
    const badge = this.product().badge;
    const base =
      'rounded-full px-3 py-1 text-[10px] font-extrabold uppercase tracking-[0.16em] shadow-sm';
    if (badge === 'Best seller' || badge === 'Favorito' || badge === 'Icónico') {
      return `${base} bg-ink-500 text-white dark:bg-white dark:text-ink-500`;
    }
    if (badge?.startsWith('-')) {
      return `${base} bg-ocean-500 text-white`;
    }
    if (badge === 'Edición limitada') {
      return `${base} bg-white/90 text-ink-500 backdrop-blur dark:bg-ink-500/85 dark:text-white`;
    }
    return `${base} bg-azure-500 text-white`;
  }

  protected addButtonClass(): string {
    const base =
      'inline-flex h-10 w-10 items-center justify-center gap-2 rounded-full text-xs font-bold transition-all duration-300 active:scale-95 sm:h-auto sm:w-auto sm:px-4 sm:py-2.5';
    return this.added()
      ? `${base} bg-emerald-500 text-white shadow-lg shadow-emerald-500/25`
      : `${base} bg-ink-500 text-white shadow-lg shadow-ink-500/20 hover:bg-ocean-600 dark:bg-white dark:text-ink-500 dark:hover:bg-horizon-400`;
  }

  protected quickView(): void {
    this.shop.openQuickView(this.product());
  }

  protected addToCart(): void {
    const product = this.product();
    this.cart.add(product, product.sizes[0], product.colors[0].name, 1);
    this.toast.show(
      `${product.name} añadido al carrito`,
      'success',
      `Talla ${product.sizes[0]} · ${product.colors[0].name}`,
    );
    this.added.set(true);
    setTimeout(() => this.added.set(false), 1800);
  }
}
