import {
  Component,
  ElementRef,
  effect,
  HostListener,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CartService, DISCOUNT_RATE } from '../../core/services/cart.service';
import { ToastService } from '../../core/services/toast.service';
import { formatPrice } from '../../core/utils/format';
import { FocusTrapDirective } from '../focus-trap/focus-trap.directive';

const WHATSAPP_NUMBER = '573001234567';

interface PaymentMethod {
  value: string;
  label: string;
  hint: string;
}

interface ConfirmedOrder {
  reference: string;
  name: string;
  phone: string;
  subtotal: number;
  discount: number;
  shipping: number;
  total: number;
}

@Component({
  selector: 'app-checkout-modal',
  imports: [ReactiveFormsModule, FocusTrapDirective],
  templateUrl: './checkout-modal.component.html',
})
export class CheckoutModalComponent {
  protected readonly cart = inject(CartService);
  private readonly fb = inject(FormBuilder);
  private readonly toast = inject(ToastService);

  protected readonly submitting = signal(false);
  protected readonly confirmed = signal<ConfirmedOrder | null>(null);
  protected readonly discountPercent = Math.round(DISCOUNT_RATE * 100);
  private readonly confirmationTitle = viewChild<ElementRef<HTMLElement>>('confirmationTitle');
  protected readonly formatPrice = formatPrice;

  protected readonly paymentMethods: PaymentMethod[] = [
    {
      value: 'efectivo',
      label: 'Efectivo',
      hint: 'Paga en el atelier al recoger tu pedido.',
    },
    {
      value: 'transferencia',
      label: 'Transferencia bancaria',
      hint: 'Te compartimos los datos por correo o WhatsApp.',
    },
    {
      value: 'contraentrega',
      label: 'Pago contra entrega',
      hint: 'Pagas cuando el pedido llegue a tu puerta.',
    },
  ];

  protected readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    phone: ['', [Validators.required, Validators.minLength(7)]],
    address: ['', [Validators.required, Validators.minLength(6)]],
    paymentMethod: ['efectivo', [Validators.required]],
  });

  constructor() {
    effect(() => {
      this.cart.checkoutOpen();
      this.confirmed.set(null);
      this.submitting.set(false);
      this.resetForm();
    });

    effect(() => {
      if (this.confirmed()) this.confirmationTitle()?.nativeElement.focus();
    });
  }

  @HostListener('document:keydown.escape')
  protected onEscape(): void {
    if (this.cart.checkoutOpen()) this.close();
  }

  protected invalid(control: 'name' | 'email' | 'phone' | 'address'): boolean {
    const field = this.form.controls[control];
    return field.invalid && (field.touched || field.dirty);
  }

  protected paymentSelected(value: string): boolean {
    return this.form.controls.paymentMethod.value === value;
  }

  protected paymentCardClass(value: string): string {
    const base =
      'flex cursor-pointer items-start gap-3 rounded-xl border p-3.5 transition-all duration-300 ';
    return (
      base +
      (this.paymentSelected(value)
        ? 'border-ocean-500 bg-ocean-500/[0.06] shadow-sm shadow-ocean-500/10 dark:border-horizon-500 dark:bg-horizon-500/10'
        : 'border-ink-500/10 bg-white hover:border-ocean-500/40 dark:border-white/10 dark:bg-white/[0.03] dark:hover:border-horizon-500/40')
    );
  }

  protected radioClass(value: string): string {
    const base =
      'mt-0.5 flex h-[18px] w-[18px] shrink-0 items-center justify-center rounded-full border-2 transition-colors ';
    return (
      base +
      (this.paymentSelected(value) ? 'border-ocean-500' : 'border-ink-500/25 dark:border-white/25')
    );
  }

  protected close(): void {
    if (this.submitting()) return;
    this.cart.closeCheckout();
  }

  protected continueShopping(): void {
    this.cart.closeCheckout();
    if (typeof document !== 'undefined') {
      document.getElementById('tienda')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }

  protected submit(): void {
    if (this.submitting() || !this.cart.items().length) return;

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const values = this.form.getRawValue();
    this.submitting.set(true);

    setTimeout(() => {
      const reference = `MAR-${Date.now().toString().slice(-6)}`;

      this.confirmed.set({
        reference,
        name: values.name.trim(),
        phone: values.phone.trim(),
        subtotal: this.cart.subtotal(),
        discount: this.cart.discount(),
        shipping: this.cart.shipping(),
        total: this.cart.total(),
      });
      this.submitting.set(false);
      this.cart.clear();
      this.resetForm();

      this.toast.show(
        'Pedido de demostración',
        'success',
        `Referencia ${reference}. Demostración: no se enviaron datos a ningún servidor ni se procesó ningún pago.`,
      );
    }, 1200);
  }

  protected orderViaWhatsApp(): void {
    if (!this.cart.items().length) return;

    const values = this.form.getRawValue();
    const lines: string[] = ['Hola MAREA Atelier, quiero confirmar este pedido:', ''];

    for (const item of this.cart.items()) {
      lines.push(
        `${item.quantity} × ${item.name} (${item.size} · ${item.color}) — ${formatPrice(
          item.price * item.quantity,
        )}`,
      );
    }

    lines.push('', `Subtotal: ${formatPrice(this.cart.subtotal())}`);

    if (this.cart.hasDiscount()) {
      lines.push(`Descuento ${this.discountPercent}%: −${formatPrice(this.cart.discount())}`);
    }

    lines.push(
      `Envío: ${this.cart.shipping() === 0 ? 'Gratis' : formatPrice(this.cart.shipping())}`,
      `Total: ${formatPrice(this.cart.total())}`,
    );

    const details: string[] = [];
    if (values.name.trim()) details.push(`Nombre: ${values.name.trim()}`);
    if (values.phone.trim()) details.push(`Teléfono: ${values.phone.trim()}`);
    if (values.address.trim()) details.push(`Dirección: ${values.address.trim()}`);
    if (values.email.trim()) details.push(`Correo: ${values.email.trim()}`);
    details.push(`Método de pago: ${this.paymentLabel(values.paymentMethod)}`);

    lines.push('', ...details);

    const url = `https://wa.me/${WHATSAPP_NUMBER}?text=${encodeURIComponent(lines.join('\n'))}`;
    window.open(url, '_blank', 'noopener,noreferrer');

    this.toast.show(
      'Abriendo WhatsApp',
      'info',
      'Envía el mensaje con tu resumen para confirmar el pedido.',
    );
    this.cart.closeCheckout();
  }

  private paymentLabel(value: string): string {
    return this.paymentMethods.find((method) => method.value === value)?.label ?? 'Efectivo';
  }

  private resetForm(): void {
    this.form.reset({
      name: '',
      email: '',
      phone: '',
      address: '',
      paymentMethod: 'efectivo',
    });
  }
}
