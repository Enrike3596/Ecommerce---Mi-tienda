import { Component, computed, effect, HostListener, inject, signal } from '@angular/core';
import { ProductColor } from '../../core/models/product.model';
import { CartService } from '../../core/services/cart.service';
import { ShopStore } from '../../core/services/shop.store';
import { ToastService } from '../../core/services/toast.service';
import { discountPercent, formatPrice } from '../../core/utils/format';
import { RatingStarsComponent } from '../rating-stars/rating-stars.component';

@Component({
  selector: 'app-product-modal',
  imports: [RatingStarsComponent],
  templateUrl: './product-modal.component.html',
})
export class ProductModalComponent {
  private readonly shop = inject(ShopStore);
  private readonly cart = inject(CartService);
  private readonly toast = inject(ToastService);

  protected readonly product = this.shop.selectedProduct;
  protected readonly activeImage = signal('');
  protected readonly selectedSize = signal('');
  protected readonly selectedColor = signal<ProductColor | null>(null);
  protected readonly quantity = signal(1);
  protected readonly formatPrice = formatPrice;

  protected readonly discount = computed(() => {
    const product = this.product();
    return product ? discountPercent(product.price, product.compareAt) : null;
  });

  constructor() {
    effect(() => {
      const product = this.product();
      if (!product) return;

      this.activeImage.set(product.images[0]);
      this.selectedSize.set(product.sizes[0]);
      this.selectedColor.set(product.colors[0]);
      this.quantity.set(1);
    });

    effect((onCleanup) => {
      const isOpen = this.product() !== null;
      document.body.style.overflow = isOpen ? 'hidden' : '';
      onCleanup(() => {
        document.body.style.overflow = '';
      });
    });
  }

  @HostListener('document:keydown.escape')
  protected onEscape(): void {
    if (this.product()) this.close();
  }

  protected close(): void {
    this.shop.closeQuickView();
  }

  protected increase(): void {
    this.quantity.update((quantity) => Math.min(10, quantity + 1));
  }

  protected decrease(): void {
    this.quantity.update((quantity) => Math.max(1, quantity - 1));
  }

  protected thumbClass(image: string): string {
    const base = 'h-16 w-14 overflow-hidden rounded-xl border-2 transition-all duration-300 ';
    return (
      base +
      (this.activeImage() === image
        ? 'border-ocean-500 shadow-md shadow-ocean-500/20'
        : 'border-transparent opacity-70 hover:opacity-100 dark:hover:border-white/20')
    );
  }

  protected colorClass(color: ProductColor): string {
    const base =
      'flex h-9 w-9 items-center justify-center rounded-full border-2 transition-all duration-300 ';
    return (
      base +
      (this.selectedColor()?.name === color.name
        ? 'border-ocean-500 shadow-sm shadow-ocean-500/25'
        : 'border-transparent hover:border-ink-500/20 dark:hover:border-white/25')
    );
  }

  protected sizeClass(size: string): string {
    const base =
      'flex h-10 min-w-10 items-center justify-center rounded-xl border px-3 text-xs font-bold transition-all duration-300 ';
    return (
      base +
      (this.selectedSize() === size
        ? 'border-ink-500 bg-ink-500 text-white shadow-md dark:border-white dark:bg-white dark:text-ink-500'
        : 'border-ink-500/15 bg-white text-ink-500 hover:border-ocean-500/50 dark:border-white/15 dark:bg-white/5 dark:text-alice-700 dark:hover:border-horizon-500/50')
    );
  }

  protected toastSizeGuide(): void {
    this.toast.show(
      'Guía de tallas',
      'info',
      'Escríbenos y te ayudamos a elegir tu talla ideal en menos de 5 minutos.',
    );
  }

  protected addToCart(): void {
    const product = this.product();
    if (!product) return;

    const size = this.selectedSize();
    const color = this.selectedColor()?.name ?? product.colors[0].name;

    this.cart.add(product, size, color, this.quantity());
    this.toast.show(
      `${product.name} añadido al carrito`,
      'success',
      `Talla ${size} · ${color} · ${this.quantity()} unidad(es)`,
    );
    this.close();
    this.cart.open();
  }
}
