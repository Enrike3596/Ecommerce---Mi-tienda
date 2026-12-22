import { Component, effect, HostListener, inject } from '@angular/core';
import { CartService, DISCOUNT_RATE } from '../../core/services/cart.service';
import { ScrollLockService } from '../../core/services/scroll-lock.service';
import { formatPrice } from '../../core/utils/format';
import { FocusTrapDirective } from '../focus-trap/focus-trap.directive';

@Component({
  selector: 'app-cart-drawer',
  imports: [FocusTrapDirective],
  templateUrl: './cart-drawer.component.html',
})
export class CartDrawerComponent {
  protected readonly cart = inject(CartService);
  private readonly scrollLock = inject(ScrollLockService);

  protected readonly discountPercent = Math.round(DISCOUNT_RATE * 100);
  protected readonly formatPrice = formatPrice;

  constructor() {
    effect((onCleanup) => {
      this.scrollLock.set('cart-drawer', this.cart.isOpen() || this.cart.checkoutOpen());
      onCleanup(() => this.scrollLock.unlock('cart-drawer'));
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
