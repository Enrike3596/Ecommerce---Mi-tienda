import { Component, effect, HostListener, inject } from '@angular/core';
import { CartService, DISCOUNT_RATE } from '../../core/services/cart.service';
import { formatPrice } from '../../core/utils/format';

@Component({
  selector: 'app-cart-drawer',
  templateUrl: './cart-drawer.component.html',
})
export class CartDrawerComponent {
  protected readonly cart = inject(CartService);

  protected readonly discountPercent = Math.round(DISCOUNT_RATE * 100);
  protected readonly formatPrice = formatPrice;

  constructor() {
    effect((onCleanup) => {
      const isOpen = this.cart.isOpen();
      const checkoutOpen = this.cart.checkoutOpen();
      document.body.style.overflow = isOpen || checkoutOpen ? 'hidden' : '';
      onCleanup(() => {
        document.body.style.overflow = '';
      });
    });
  }

  @HostListener('document:keydown.escape')
  protected onEscape(): void {
    if (this.cart.isOpen()) this.cart.close();
  }

  protected checkout(): void {
    this.cart.openCheckout();
  }

  protected continueShopping(): void {
    this.cart.close();
    document.getElementById('tienda')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}
