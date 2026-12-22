import { Component, inject, signal } from '@angular/core';
import { CategoryId } from '../../core/models/product.model';
import { ShopStore } from '../../core/services/shop.store';
import { ToastService } from '../../core/services/toast.service';

@Component({
  selector: 'app-footer',
  templateUrl: './footer.component.html',
})
export class FooterComponent {
  private readonly toast = inject(ToastService);
  private readonly shop = inject(ShopStore);

  protected readonly year = new Date().getFullYear();
  protected readonly email = signal('');

  protected readonly paymentMethods = [
    { name: 'Visa', src: 'payments/visa.svg' },
    { name: 'Mastercard', src: 'payments/mastercard.svg' },
    { name: 'PSE', src: 'payments/pse.svg' },
    { name: 'Nequi', src: 'payments/nequi.svg' },
    { name: 'Efecty', src: 'payments/efecty.svg' },
  ];

  protected readonly shopLinks: { label: string; category: CategoryId }[] = [
    { label: 'Novedades', category: 'mujer' },
    { label: 'Mujer', category: 'mujer' },
    { label: 'Hombre', category: 'hombre' },
    { label: 'Abrigos', category: 'abrigos' },
    { label: 'Accesorios', category: 'accesorios' },
  ];

  protected onEmail(event: Event): void {
    this.email.set((event.target as HTMLInputElement).value);
  }

  protected subscribe(event: Event): void {
    event.preventDefault();
    const email = this.email().trim();
    const isValid = /^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email);

    if (!isValid) {
      this.toast.show('Correo no válido', 'error', 'Ingresa un correo electrónico real para suscribirte.');
      return;
    }

    this.toast.show(
      'Bienvenido al círculo MAREA',
      'success',
      'Revisa tu bandeja: te enviamos el código de 10% de bienvenida.',
    );
    this.email.set('');
  }

  protected selectCategory(category: CategoryId): void {
    this.shop.setCategory(category);
    document.getElementById('tienda')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}
