import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ToastService } from '../../../../core/services/toast.service';
import { ContactComponent } from './contact.component';

describe('ContactComponent', () => {
  let fixture: ComponentFixture<ContactComponent>;
  let toast: ToastService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ContactComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(ContactComponent);
    toast = TestBed.inject(ToastService);
    fixture.detectChanges();
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  const host = () => fixture.nativeElement as HTMLElement;

  function type(selector: string, value: string): void {
    const input = host().querySelector<HTMLInputElement | HTMLTextAreaElement>(selector)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  function setPrivacy(checked: boolean): void {
    const checkbox = host().querySelector<HTMLInputElement>('input[type="checkbox"]')!;
    checkbox.checked = checked;
    checkbox.dispatchEvent(new Event('change'));
  }

  function submit(): void {
    fixture.detectChanges();
    const form = host().querySelector('form')!;
    form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();
  }

  function fillValid(): void {
    type('#contact-name', 'Ana Pérez');
    type('#contact-email', 'ana@example.com');
    type('#contact-phone', '3001234567');
    type('#contact-message', 'Necesito ayuda para elegir mi talla.');
    setPrivacy(true);
  }

  it('muestra la información de contacto y los campos del formulario', () => {
    const text = host().textContent ?? '';
    expect(text).toContain('Hablemos de tu');
    expect(text).toContain('hola@marea-atelier.com');
    expect(text).toContain('Parque 93, Bogotá');
    expect(host().querySelector('#contact-name')).toBeTruthy();
    expect(host().querySelector('#contact-email')).toBeTruthy();
    expect(host().querySelector('#contact-subject')).toBeTruthy();
    expect(host().querySelector('#contact-message')).toBeTruthy();
  });

  it('rechaza un envío vacío con errores visibles y toast de error', () => {
    submit();

    expect(toast.toasts()).toHaveLength(1);
    expect(toast.toasts()[0]).toMatchObject({
      type: 'error',
      message: 'Revisa los campos',
    });
    const text = host().textContent ?? '';
    expect(text).toContain('Escribe tu nombre.');
    expect(text).toContain('Correo no válido.');
    expect(text).toContain('Escribe al menos 10 caracteres.');
    expect(text).toContain('Debes aceptar la política de privacidad.');
    expect(host().querySelector('[role="status"]')).toBeNull();
    expect(host().querySelector<HTMLButtonElement>('button[type="submit"]')?.disabled).toBe(false);
  });

  it('valida longitudes mínimas, formato de correo y aceptación de privacidad', () => {
    type('#contact-name', 'A');
    type('#contact-email', 'correo-invalido');
    type('#contact-message', '123456789'); // 9 caracteres
    submit();

    const text = host().textContent ?? '';
    expect(text).toContain('Escribe tu nombre.');
    expect(text).toContain('Correo no válido.');
    expect(text).toContain('Escribe al menos 10 caracteres.');
    expect(text).toContain('Debes aceptar la política de privacidad.');
    expect(toast.toasts()[0].type).toBe('error');
  });

  it('envía el formulario válido, muestra estado de carga, confirmación y lo reinicia', () => {
    vi.useFakeTimers();
    fillValid();
    submit();

    const button = host().querySelector<HTMLButtonElement>('button[type="submit"]')!;
    expect(button.disabled).toBe(true);
    expect(button.textContent).toContain('Enviando');
    expect(host().querySelector('[role="status"]')).toBeNull();
    expect(toast.toasts()).toHaveLength(0);

    vi.advanceTimersByTime(999);
    fixture.detectChanges();
    expect(host().querySelector('[role="status"]')).toBeNull();

    vi.advanceTimersByTime(1);
    fixture.detectChanges();

    const status = host().querySelector('[role="status"]');
    expect(status?.textContent).toContain('Mensaje de demostración registrado');
    expect(status?.textContent).toContain('Demostración: no se enviaron datos a ningún servidor.');
    expect(toast.toasts()).toHaveLength(1);
    expect(toast.toasts()[0].type).toBe('success');
    expect(toast.toasts()[0].message).toBe('Mensaje de demostración');
    expect(toast.toasts()[0].detail).toBe('Demostración: no se enviaron datos a ningún servidor.');

    const buttonAfter = host().querySelector<HTMLButtonElement>('button[type="submit"]')!;
    expect(buttonAfter.disabled).toBe(false);
    expect(buttonAfter.textContent).toContain('Enviar mensaje');
    expect(host().querySelector<HTMLInputElement>('#contact-name')?.value).toBe('');
    expect(host().querySelector<HTMLInputElement>('#contact-email')?.value).toBe('');
    expect(host().querySelector<HTMLInputElement>('#contact-phone')?.value).toBe('');
    expect(host().querySelector<HTMLTextAreaElement>('#contact-message')?.value).toBe('');
    expect(host().querySelector<HTMLSelectElement>('#contact-subject')?.value).toBe(
      'Consulta general',
    );
    expect(host().querySelector<HTMLInputElement>('input[type="checkbox"]')?.checked).toBe(false);
  });

  it('acepta un mensaje de 10 caracteres exactos y nombre de 2', () => {
    vi.useFakeTimers();
    type('#contact-name', 'Al');
    type('#contact-email', 'al@example.com');
    type('#contact-message', '1234567890');
    setPrivacy(true);
    submit();

    expect(toast.toasts()).toHaveLength(0);
    vi.advanceTimersByTime(1000);
    fixture.detectChanges();

    expect(toast.toasts()[0].message).toBe('Mensaje de demostración');
    expect(host().querySelector('[role="status"]')).toBeTruthy();
  });

  it('ignora envíos repetidos mientras el formulario está enviando', () => {
    vi.useFakeTimers();
    fillValid();
    submit();
    expect(host().querySelector<HTMLButtonElement>('button[type="submit"]')?.disabled).toBe(true);

    const form = host().querySelector('form')!;
    form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();

    vi.advanceTimersByTime(1000);
    fixture.detectChanges();
    expect(toast.toasts()).toHaveLength(1);

    vi.advanceTimersByTime(500);
    fixture.detectChanges();
    expect(toast.toasts()).toHaveLength(1);
  });

  it('marca los campos inválidos con aria-invalid y los asocia a su mensaje de error', () => {
    submit();

    const name = host().querySelector<HTMLInputElement>('#contact-name')!;
    const email = host().querySelector<HTMLInputElement>('#contact-email')!;
    const message = host().querySelector<HTMLTextAreaElement>('#contact-message')!;
    const privacy = host().querySelector<HTMLInputElement>('input[type="checkbox"]')!;

    expect(name.getAttribute('aria-invalid')).toBe('true');
    expect(name.getAttribute('aria-describedby')).toBe('contact-name-error');
    expect(host().querySelector('#contact-name-error')?.textContent).toContain('Escribe tu nombre.');
    expect(email.getAttribute('aria-invalid')).toBe('true');
    expect(email.getAttribute('aria-describedby')).toBe('contact-email-error');
    expect(message.getAttribute('aria-invalid')).toBe('true');
    expect(message.getAttribute('aria-describedby')).toBe('contact-message-error');
    expect(privacy.getAttribute('aria-invalid')).toBe('true');
    expect(privacy.getAttribute('aria-describedby')).toBe('contact-privacy-error');

    type('#contact-name', 'Ana Pérez');
    type('#contact-email', 'ana@example.com');
    type('#contact-message', 'Necesito ayuda para elegir mi talla.');
    fixture.detectChanges();
    expect(name.getAttribute('aria-invalid')).toBeNull();
    expect(email.getAttribute('aria-invalid')).toBeNull();
    expect(message.getAttribute('aria-invalid')).toBeNull();
  });
});
