import { Component, HostListener, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { CartService } from './core/services/cart.service';
import { CartDrawerComponent } from './shared/cart-drawer/cart-drawer.component';
import { CheckoutModalComponent } from './shared/checkout-modal/checkout-modal.component';
import { FocusTrapDirective } from './shared/focus-trap/focus-trap.directive';
import { FooterComponent } from './shared/footer/footer.component';
import { HeaderComponent } from './shared/header/header.component';
import { ProductModalComponent } from './shared/product-modal/product-modal.component';
import { ToastComponent } from './shared/toast/toast.component';

@Component({
  imports: [
    RouterOutlet,
    HeaderComponent,
    FooterComponent,
    CartDrawerComponent,
    CheckoutModalComponent,
    FocusTrapDirective,
    ProductModalComponent,
    ToastComponent,
  ],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly cart = inject(CartService);
  protected readonly showBackToTop = signal(false);

  @HostListener('window:scroll')
  protected onScroll(): void {
    this.showBackToTop.set(window.scrollY > 700);
  }

  @HostListener('document:keydown.escape')
  protected onEscape(): void {
    if (this.cart.checkoutOpen() && !document.querySelector('app-checkout-modal')) {
      this.cart.closeCheckout();
    }
  }

  protected scrollToTop(): void {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
}
