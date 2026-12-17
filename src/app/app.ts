import { Component, HostListener, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { CartDrawerComponent } from './shared/cart-drawer/cart-drawer.component';
import { CheckoutModalComponent } from './shared/checkout-modal/checkout-modal.component';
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
    ProductModalComponent,
    ToastComponent,
  ],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly showBackToTop = signal(false);

  @HostListener('window:scroll')
  protected onScroll(): void {
    this.showBackToTop.set(window.scrollY > 700);
  }

  protected scrollToTop(): void {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
}
