import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PRODUCTS } from '../../core/data/products.data';
import { Product } from '../../core/models/product.model';
import { CartService } from '../../core/services/cart.service';
import { ToastService } from '../../core/services/toast.service';
import { CheckoutModalComponent } from './checkout-modal.component';

describe('CheckoutModalComponent', () => {
  let fixture: ComponentFixture<CheckoutModalComponent>;
  let cart: CartService;
  let toast: ToastService;

  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [CheckoutModalComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(CheckoutModalComponent);
    cart = TestBed.inject(CartService);
    toast = TestBed.inject(ToastService);
    fixture.detectChanges();
  });

  afterEach(() => {
    vi.useRealTimers();
    document.body.style.overflow = '';
    document.getElementById('tienda')?.remove();
    localStorage.clear();
  });

  const host = () => fixture.nativeElement as HTMLElement;

  async function openCheckout(product: Product = PRODUCTS[0], quantity = 1): Promise<void> {
    cart.add(product, 'S', 'Blanco', quantity);
    cart.openCheckout();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  function type(selector: string, value: string): void {
    const input = host().querySelector<HTMLInputElement>(selector)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  function fillValid(): void {
    type('#checkout-name', 'Ana Pérez');
    type('#checkout-email', 'ana@example.com');
    type('#checkout-phone', '3001234567');
    type('#checkout-address', 'Calle 93 # 12-34, Bogotá');
  }

  function submit(): void {
    fixture.detectChanges();
    const form = host().querySelector('form')!;
    form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();
  }

  function buttonByText(text: string): HTMLButtonElement {
    const button = Array.from(host().querySelectorAll('button')).find(
      (el) => el.textContent?.trim() === text,
    );
    if (!button) throw new Error(`No se encontró el botón "${text}"`);
    return button;
  }

  function paymentInput(labelText: string): HTMLInputElement {
    const labels = Array.from(host().querySelectorAll<HTMLLabelElement>('label'));
    const label = labels.find((el) => el.textContent?.includes(labelText));
    const input = label?.querySelector<HTMLInputElement>('input[type="radio"]');
    if (!input) throw new Error(`No se encontró el método de pago "${labelText}"`);
    return input;
  }

  async function confirmOrder(): Promise<string> {
    if (!cart.checkoutOpen()) await openCheckout();
    vi.useFakeTimers();
    fillValid();
    submit();
    vi.advanceTimersByTime(1200);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    const match = /MAR-\d{6}/.exec(host().textContent ?? '');
    return match?.[0] ?? '';
  }

  it('no renderiza nada mientras checkout está cerrado', () => {
    expect(host().querySelector('[role="dialog"]')).toBeNull();
    expect(cart.checkoutOpen()).toBe(false);
  });

  it('muestra el formulario, el resumen del pedido y los métodos de pago', async () => {
    await openCheckout(PRODUCTS[0], 1);

    const dialog = host().querySelector('[role="dialog"]')!;
    expect(dialog.getAttribute('aria-modal')).toBe('true');
    expect(dialog.getAttribute('aria-labelledby')).toBe('checkout-title');
    expect(host().querySelector('#checkout-title')?.textContent?.trim()).toBe(
      'Confirma tus datos',
    );

    const text = host().textContent ?? '';
    expect(text).toContain('1 × Camiseta Costa');
    expect(text).toContain('S · Blanco');
    expect(text).toContain('$ 129.900');
    expect(text).toContain('$ 15.000');
    expect(text).toContain('$ 144.900');
    expect(text).toContain('Efectivo');
    expect(text).toContain('Transferencia bancaria');
    expect(text).toContain('Pago contra entrega');
    expect(buttonByText('Confirmar pedido').disabled).toBe(false);
  });

  it('selecciona Efectivo por defecto y permite cambiar de método de pago', async () => {
    await openCheckout();

    const efectivo = paymentInput('Efectivo');
    const transferencia = paymentInput('Transferencia bancaria');
    expect(efectivo.checked).toBe(true);
    expect(transferencia.checked).toBe(false);

    transferencia.click();
    fixture.detectChanges();

    expect(transferencia.checked).toBe(true);
    expect(efectivo.checked).toBe(false);
    const transferLabel = transferencia.closest('label')!;
    expect(transferLabel.className).toContain('border-ocean-500');
  });

  it('bloquea el envío inválido y muestra todos los errores sin modificar el carrito', async () => {
    await openCheckout();

    submit();

    const text = host().textContent ?? '';
    expect(text).toContain('Escribe tu nombre completo.');
    expect(text).toContain('Ingresa un correo válido.');
    expect(text).toContain('Ingresa un teléfono de contacto.');
    expect(text).toContain('Escribe una dirección de entrega.');
    expect(toast.toasts()).toHaveLength(0);
    expect(cart.count()).toBe(1);
    expect(host().textContent).not.toContain('Pedido de demostración');
  });

  it('valida longitudes mínimas de nombre, teléfono y dirección y formato de correo', async () => {
    await openCheckout();
    type('#checkout-name', 'Al'); // < 3
    type('#checkout-email', 'correo-invalido');
    type('#checkout-phone', '123456'); // < 7
    type('#checkout-address', 'Calle'); // < 6

    submit();

    const text = host().textContent ?? '';
    expect(text).toContain('Escribe tu nombre completo.');
    expect(text).toContain('Ingresa un correo válido.');
    expect(text).toContain('Ingresa un teléfono de contacto.');
    expect(text).toContain('Escribe una dirección de entrega.');
    expect(toast.toasts()).toHaveLength(0);
    expect(cart.checkoutOpen()).toBe(true);
  });

  it('procesa el pedido con estado de carga, confirma, limpia el carrito y notifica', async () => {
    vi.useFakeTimers();
    await openCheckout(PRODUCTS[0], 1);
    fillValid();
    submit();

    let submitButton = host().querySelector<HTMLButtonElement>('button[type="submit"]')!;
    expect(submitButton.disabled).toBe(true);
    expect(submitButton.textContent).toContain('Registrando pedido');
    expect(cart.count()).toBe(1);
    expect(host().textContent).not.toContain('Pedido de demostración');

    vi.advanceTimersByTime(1199);
    fixture.detectChanges();
    expect(host().textContent).not.toContain('Pedido de demostración');

    vi.advanceTimersByTime(1);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const text = host().textContent ?? '';
    const match = /#?(MAR-\d{6})/.exec(text);
    const reference = match?.[1] ?? '';
    expect(reference).not.toBe('');
    expect(text).toContain('Pedido de demostración');
    expect(text).toContain(`#${reference}`);
    expect(text).toContain('¡Gracias, Ana!');
    expect(text).toContain('3001234567');
    expect(text).toContain('Demostración: no se enviaron datos a ningún servidor ni se realizó ningún cobro.');
    expect(text).toContain('$ 129.900');
    expect(text).toContain('$ 15.000');
    expect(text).toContain('$ 144.900');
    expect(text).not.toContain('Descuento 10%');
    expect(cart.count()).toBe(0);
    expect(cart.items()).toEqual([]);

    expect(toast.toasts()).toHaveLength(1);
    expect(toast.toasts()[0]).toMatchObject({
      type: 'success',
      message: 'Pedido de demostración',
    });
    expect(toast.toasts()[0].detail).toContain(`Referencia ${reference}`);
    expect(toast.toasts()[0].detail).toContain('Demostración: no se enviaron datos a ningún servidor');

    expect(host().querySelector('button[type="submit"]')).toBeNull();
    expect(buttonByText('Seguir comprando').disabled).toBe(false);
  });

  it('al confirmar enfoca el título y anuncia la confirmación a lectores de pantalla', async () => {
    await confirmOrder();

    const title = host().querySelector<HTMLElement>('#checkout-title')!;
    const status = host().querySelector<HTMLElement>('[role="status"]')!;

    expect(title.textContent).toContain('¡Gracias, Ana!');
    expect(title.getAttribute('tabindex')).toBe('-1');
    expect(status.getAttribute('aria-live')).toBe('polite');
    expect(status.contains(title)).toBe(true);
    expect(document.activeElement).toBe(title);
  });

  it('guarda en la confirmación los totales con descuento y envío gratis', async () => {
    vi.useFakeTimers();
    await openCheckout({ ...PRODUCTS[0], price: 500000 }, 1);
    fillValid();
    submit();
    vi.advanceTimersByTime(1200);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const text = host().textContent ?? '';
    expect(text).toContain('$ 500.000');
    expect(text).toContain('Descuento 10%');
    expect(text).toContain('−$ 50.000');
    expect(text).toContain('Gratis');
    expect(text).toContain('$ 450.000');
  });

  it('impide cerrar mientras se está registrando el pedido', async () => {
    vi.useFakeTimers();
    await openCheckout();
    fillValid();
    submit();

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();
    expect(cart.checkoutOpen()).toBe(true);

    host().querySelector<HTMLButtonElement>('button[aria-label="Cerrar"]')!.click();
    fixture.detectChanges();
    expect(cart.checkoutOpen()).toBe(true);

    vi.advanceTimersByTime(1200);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    host().querySelector<HTMLButtonElement>('button[aria-label="Cerrar"]')!.click();
    fixture.detectChanges();
    expect(cart.checkoutOpen()).toBe(false);
  });

  it('al reabrir con un nuevo pedido vuelve al formulario y no conserva la confirmación anterior', async () => {
    await confirmOrder();
    expect(host().textContent).toContain('Pedido de demostración');

    cart.closeCheckout();
    fixture.detectChanges();
    await fixture.whenStable();
    cart.add(PRODUCTS[1], 'XS', 'Azul marea', 1);
    cart.openCheckout();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(host().textContent).not.toContain('Pedido de demostración');
    expect(host().querySelector('#checkout-title')?.textContent?.trim()).toBe(
      'Confirma tus datos',
    );
    expect(host().textContent).toContain('Camiseta Marea');
    expect(buttonByText('Confirmar pedido')).toBeTruthy();
  });

  it('cierra con Escape, botón Cerrar y clic en el fondo cuando no está enviando', async () => {
    await openCheckout();
    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();
    expect(cart.checkoutOpen()).toBe(false);

    cart.openCheckout();
    fixture.detectChanges();
    host().querySelector<HTMLButtonElement>('button[aria-label="Cerrar"]')!.click();
    fixture.detectChanges();
    expect(cart.checkoutOpen()).toBe(false);

    cart.openCheckout();
    fixture.detectChanges();
    host().querySelector<HTMLElement>('[role="dialog"]')!.click();
    fixture.detectChanges();
    expect(cart.checkoutOpen()).toBe(false);
  });

  it('Seguir comprando tras confirmar cierra el checkout y hace scroll al catálogo', async () => {
    await confirmOrder();
    const tienda = document.createElement('div');
    tienda.id = 'tienda';
    const scrollIntoView = vi.fn();
    Object.defineProperty(tienda, 'scrollIntoView', { value: scrollIntoView, configurable: true });
    document.body.appendChild(tienda);

    buttonByText('Seguir comprando').click();
    fixture.detectChanges();

    expect(cart.checkoutOpen()).toBe(false);
    expect(scrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth', block: 'start' });
  });

  it('Confirmar por WhatsApp abre wa.me con el resumen codificado y no vacía el carrito', async () => {
    await openCheckout(PRODUCTS[0], 2);
    fillValid();
    paymentInput('Transferencia bancaria').click();
    fixture.detectChanges();
    const openSpy = vi.spyOn(window, 'open').mockReturnValue(null);

    try {
      buttonByText('Confirmar por WhatsApp').click();
      fixture.detectChanges();

      expect(openSpy).toHaveBeenCalledTimes(1);
      const [urlArg, target, features] = openSpy.mock.calls[0];
      expect(typeof urlArg).toBe('string');
      const url = String(urlArg);
      expect(url.startsWith('https://wa.me/573001234567?text=')).toBe(true);
      expect(target).toBe('_blank');
      expect(features).toBe('noopener,noreferrer');

      const message = decodeURIComponent(url.split('?text=')[1]);
      expect(message).toContain('2 × Camiseta Costa (S · Blanco) — $ 259.800');
      expect(message).toContain('Subtotal: $ 259.800');
      expect(message).toContain('Envío: $ 15.000');
      expect(message).toContain('Total: $ 274.800');
      expect(message).toContain('Nombre: Ana Pérez');
      expect(message).toContain('Teléfono: 3001234567');
      expect(message).toContain('Dirección: Calle 93 # 12-34, Bogotá');
      expect(message).toContain('Correo: ana@example.com');
      expect(message).toContain('Método de pago: Transferencia bancaria');

      expect(toast.toasts()).toHaveLength(1);
      expect(toast.toasts()[0]).toMatchObject({
        type: 'info',
        message: 'Abriendo WhatsApp',
      });
      expect(cart.checkoutOpen()).toBe(false);
      expect(cart.count()).toBe(2);
    } finally {
      openSpy.mockRestore();
    }
  });

  it('WhatsApp incluye descuento y envío gratis cuando el subtotal alcanza el umbral', async () => {
    await openCheckout({ ...PRODUCTS[0], price: 500000 }, 1);
    const openSpy = vi.spyOn(window, 'open').mockReturnValue(null);
    try {
      buttonByText('Confirmar por WhatsApp').click();
      fixture.detectChanges();

      const url = String(openSpy.mock.calls[0][0]);
      const message = decodeURIComponent(url.split('?text=')[1]);
      expect(message).toContain('Descuento 10%: −$ 50.000');
      expect(message).toContain('Envío: Gratis');
      expect(message).toContain('Total: $ 450.000');
      expect(message).toContain('Método de pago: Efectivo');
    } finally {
      openSpy.mockRestore();
    }
  });

  it('marca los campos inválidos con aria-invalid y los asocia a su mensaje de error', async () => {
    await openCheckout();
    submit();

    const name = host().querySelector<HTMLInputElement>('#checkout-name')!;
    expect(name.getAttribute('aria-invalid')).toBe('true');
    expect(name.getAttribute('aria-describedby')).toBe('checkout-name-error');
    expect(host().querySelector('#checkout-name-error')?.textContent).toContain(
      'Escribe tu nombre completo.',
    );
    expect(host().querySelector<HTMLInputElement>('#checkout-email')?.getAttribute('aria-invalid')).toBe('true');
    expect(host().querySelector<HTMLInputElement>('#checkout-phone')?.getAttribute('aria-invalid')).toBe('true');
    expect(host().querySelector<HTMLInputElement>('#checkout-address')?.getAttribute('aria-invalid')).toBe('true');

    type('#checkout-name', 'Ana Pérez');
    fixture.detectChanges();
    expect(name.getAttribute('aria-invalid')).toBeNull();
    expect(name.getAttribute('aria-describedby')).toBeNull();
  });

  it('reinicia el formulario al cerrar y reabrir, incluido el método de pago', async () => {
    await openCheckout();
    submit();
    expect(host().textContent).toContain('Escribe tu nombre completo.');

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();
    expect(cart.checkoutOpen()).toBe(false);

    cart.openCheckout();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(host().textContent).not.toContain('Escribe tu nombre completo.');
    expect(host().querySelector<HTMLInputElement>('#checkout-name')?.value).toBe('');
    expect(host().querySelector<HTMLInputElement>('#checkout-name')?.getAttribute('aria-invalid')).toBeNull();
    expect(paymentInput('Efectivo').checked).toBe(true);

    fillValid();
    paymentInput('Transferencia bancaria').click();
    fixture.detectChanges();
    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();

    cart.openCheckout();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(host().querySelector<HTMLInputElement>('#checkout-name')?.value).toBe('');
    expect(host().querySelector<HTMLInputElement>('#checkout-email')?.value).toBe('');
    expect(host().querySelector<HTMLInputElement>('#checkout-phone')?.value).toBe('');
    expect(host().querySelector<HTMLInputElement>('#checkout-address')?.value).toBe('');
    expect(paymentInput('Efectivo').checked).toBe(true);
    expect(paymentInput('Transferencia bancaria').checked).toBe(false);
  });

  it('bloquea el scroll mientras está abierto y lo libera al cerrarse', async () => {
    await openCheckout();
    expect(document.body.style.overflow).toBe('hidden');

    cart.closeCheckout();
    fixture.detectChanges();
    await fixture.whenStable();
    expect(document.body.style.overflow).toBe('');
  });

  it('no permite confirmar ni abrir WhatsApp si el carrito está vacío', async () => {
    cart.checkoutOpen.set(true);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const openSpy = vi.spyOn(window, 'open').mockReturnValue(null);
    try {
      const submitButton = host().querySelector<HTMLButtonElement>('button[type="submit"]')!;
      expect(submitButton.disabled).toBe(true);

      buttonByText('Confirmar por WhatsApp').click();
      fixture.detectChanges();

      expect(openSpy).not.toHaveBeenCalled();
      expect(cart.checkoutOpen()).toBe(true);
      expect(cart.count()).toBe(0);
    } finally {
      openSpy.mockRestore();
    }
  });
});
