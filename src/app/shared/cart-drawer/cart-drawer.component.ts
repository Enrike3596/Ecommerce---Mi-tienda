import { Component, effect, HostListener, inject, signal } from '@angular/core';
import { CartService, DISCOUNT_RATE } from '../../core/services/cart.service';
import { ToastService } from '../../core/services/toast.service';
import { formatPrice } from '../../core/utils/format';

@Component({
  selector: 'app-cart-drawer',
  templateUrl: './cart-drawer.component.html',
})
export class CartDrawerComponent {
  protected readonly cart = inject(CartService);
  private readonly toast = inject(ToastService);

  protected readonly checkingOut = signal(false);
  protected readonly discountPercent = Math.round(DISCOUNT_RATE * 100);
  protected readonly formatPrice = formatPrice;

  constructor() {
    effect((onCleanup) => {
      const isOpen = this.cart.isOpen();
      document.body.style.overflow = isOpen ? 'hidden' : '';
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
    if (!this.cart.items().length || this.checkingOut()) return;

    this.checkingOut.set(true);
    setTimeout(() => {
      this.checkingOut.set(false);
      this.cart.clear();
      this.cart.close();
      this.toast.show(
        '¡Pedido confirmado!',
        'success',
        'Gracias por comprar en MAREA. Te enviamos el detalle por correo.',
      );
    }, 1400);
  }

  protected continueShopping(): void {
    this.cart.close();
    document.getElementById('tienda')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}
