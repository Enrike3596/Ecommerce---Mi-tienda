import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ToastService } from '../../core/services/toast.service';
import { AuthModalComponent } from './auth-modal.component';

describe('AuthModalComponent', () => {
  let fixture: ComponentFixture<AuthModalComponent>;
  let toast: ToastService;
  let closedCount: number;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AuthModalComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(AuthModalComponent);
    toast = TestBed.inject(ToastService);
    closedCount = 0;
    fixture.componentInstance.closed.subscribe(() => {
      closedCount++;
    });
    fixture.detectChanges();
  });

  afterEach(() => {
    document.body.style.overflow = '';
  });

  const host = () => fixture.nativeElement as HTMLElement;

  async function openModal(): Promise<void> {
    fixture.componentRef.setInput('open', true);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  async function closeInput(): Promise<void> {
    fixture.componentRef.setInput('open', false);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  function type(selector: string, value: string): void {
    const input = host().querySelector<HTMLInputElement>(selector)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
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

  it('permanece cerrado y sin bloquear el scroll cuando open es false', () => {
    expect(host().querySelector('[role="dialog"]')).toBeNull();
    expect(document.body.style.overflow).toBe('');
  });

  it('al abrir muestra el modo iniciar sesión, bloquea el scroll y oculta el nombre', async () => {
    await openModal();

    const dialog = host().querySelector('[role="dialog"]')!;
    expect(dialog.getAttribute('aria-modal')).toBe('true');
    expect(dialog.getAttribute('aria-label')).toBe('Acceso a tu cuenta');
    expect(host().textContent).toContain('Bienvenido de nuevo');
    expect(host().querySelector('#auth-name')).toBeNull();
    expect(host().querySelector<HTMLInputElement>('#auth-email')).toBeTruthy();
    expect(host().querySelector<HTMLInputElement>('#auth-password')?.type).toBe('password');
    expect(host().querySelector<HTMLInputElement>('input[type="checkbox"]')?.checked).toBe(true);
    expect(host().querySelector<HTMLButtonElement>('button[type="submit"]')?.textContent?.trim()).toBe(
      'Iniciar sesión',
    );
    expect(document.body.style.overflow).toBe('hidden');
  });

  it('emite closed al pulsar cerrar, con Escape y libera el scroll al cerrarse', async () => {
    await openModal();
    host().querySelector<HTMLButtonElement>('button[aria-label="Cerrar"]')!.click();
    expect(closedCount).toBe(1);

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    expect(closedCount).toBe(2);

    await closeInput();
    expect(host().querySelector('[role="dialog"]')).toBeNull();
    expect(document.body.style.overflow).toBe('');

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    expect(closedCount).toBe(2);
  });

  it('valida correo y contraseña en inicio de sesión sin emitir toast ni cerrar si es inválido', async () => {
    await openModal();

    submit();
    expect(host().textContent).toContain('Ingresa un correo válido.');
    expect(host().textContent).toContain('Mínimo 6 caracteres.');
    expect(toast.toasts()).toHaveLength(0);
    expect(closedCount).toBe(0);

    type('#auth-email', 'correo-invalido');
    type('#auth-password', '123456');
    submit();
    expect(host().textContent).toContain('Ingresa un correo válido.');
    expect(toast.toasts()).toHaveLength(0);

    type('#auth-email', 'ana@example.com');
    type('#auth-password', '12345');
    submit();
    expect(host().textContent).toContain('Mínimo 6 caracteres.');
    expect(toast.toasts()).toHaveLength(0);
    expect(closedCount).toBe(0);
  });

  it('inicia sesión de demostración, muestra aviso de demo, resetea el formulario y cierra', async () => {
    await openModal();
    type('#auth-email', 'ana@example.com');
    type('#auth-password', '123456');
    submit();

    expect(toast.toasts()).toHaveLength(1);
    expect(toast.toasts()[0]).toMatchObject({
      type: 'success',
      message: 'Sesión de demostración',
      detail: 'Demostración: no se enviaron datos a ningún servidor.',
    });
    expect(closedCount).toBe(1);
    expect(host().querySelector<HTMLInputElement>('#auth-email')?.value).toBe('');
    expect(host().querySelector<HTMLInputElement>('#auth-password')?.value).toBe('');
    expect(host().querySelector<HTMLInputElement>('input[type="checkbox"]')?.checked).toBe(true);
  });

  it('alterna la visibilidad de la contraseña con etiquetas accesibles', async () => {
    await openModal();
    const password = host().querySelector<HTMLInputElement>('#auth-password')!;
    const toggle = host().querySelector<HTMLButtonElement>(
      'button[aria-label="Mostrar contraseña"]',
    )!;

    toggle.click();
    fixture.detectChanges();
    expect(password.type).toBe('text');
    expect(
      host().querySelector<HTMLButtonElement>('button[aria-label="Ocultar contraseña"]'),
    ).toBeTruthy();

    host().querySelector<HTMLButtonElement>('button[aria-label="Ocultar contraseña"]')!.click();
    fixture.detectChanges();
    expect(password.type).toBe('password');
  });

  it('en modo registro exige nombre con error en línea y muestra aviso de demostración al crear cuenta', async () => {
    await openModal();
    buttonByText('Crear cuenta').click();
    fixture.detectChanges();

    expect(host().textContent).toContain('Crea tu cuenta');
    expect(host().querySelector('#auth-name')).toBeTruthy();

    type('#auth-email', 'ana@example.com');
    type('#auth-password', '123456');
    submit();

    expect(host().textContent).toContain('Escribe tu nombre.');
    const nameInput = host().querySelector<HTMLInputElement>('#auth-name')!;
    expect(nameInput.getAttribute('aria-invalid')).toBe('true');
    expect(nameInput.getAttribute('aria-describedby')).toBe('auth-name-error');
    expect(toast.toasts()).toHaveLength(0);
    expect(closedCount).toBe(0);

    type('#auth-name', 'Ana Pérez');
    submit();

    expect(toast.toasts()).toHaveLength(1);
    expect(toast.toasts()[0]).toMatchObject({
      type: 'success',
      message: 'Cuenta de demostración creada',
      detail: 'Demostración: no se enviaron datos a ningún servidor.',
    });
    expect(closedCount).toBe(1);
  });

  it('asocia los errores de correo y contraseña con aria-invalid y aria-describedby', async () => {
    await openModal();
    submit();

    const email = host().querySelector<HTMLInputElement>('#auth-email')!;
    const password = host().querySelector<HTMLInputElement>('#auth-password')!;
    expect(email.getAttribute('aria-invalid')).toBe('true');
    expect(email.getAttribute('aria-describedby')).toBe('auth-email-error');
    expect(host().querySelector('#auth-email-error')?.textContent).toContain('Ingresa un correo válido.');
    expect(password.getAttribute('aria-invalid')).toBe('true');
    expect(password.getAttribute('aria-describedby')).toBe('auth-password-error');
    expect(host().querySelector('#auth-password-error')?.textContent).toContain('Mínimo 6 caracteres.');

    type('#auth-email', 'ana@example.com');
    type('#auth-password', '123456');
    fixture.detectChanges();
    expect(email.getAttribute('aria-invalid')).toBeNull();
    expect(password.getAttribute('aria-invalid')).toBeNull();
  });

  it('reinicia modo, campos y errores al cerrar y volver a abrir', async () => {
    await openModal();
    buttonByText('Crear cuenta').click();
    fixture.detectChanges();
    type('#auth-email', 'ana@example.com');
    type('#auth-password', '123456');
    submit();
    expect(host().textContent).toContain('Escribe tu nombre.');
    expect(closedCount).toBe(0);

    await closeInput();
    await openModal();

    expect(host().textContent).toContain('Bienvenido de nuevo');
    expect(host().querySelector('#auth-name')).toBeNull();
    expect(host().querySelector<HTMLInputElement>('#auth-email')?.value).toBe('');
    expect(host().querySelector<HTMLInputElement>('#auth-password')?.value).toBe('');
    expect(host().querySelector<HTMLInputElement>('input[type="checkbox"]')?.checked).toBe(true);
    expect(host().textContent).not.toContain('Escribe tu nombre.');
    expect(host().textContent).not.toContain('Ingresa un correo válido.');
  });

  it('al cambiar de modo limpia el nombre de registro', async () => {
    await openModal();
    buttonByText('Crear cuenta').click();
    fixture.detectChanges();
    type('#auth-name', 'Ana');
    type('#auth-email', 'ana@example.com');
    fixture.detectChanges();

    buttonByText('Iniciar sesión').click();
    fixture.detectChanges();
    expect(host().querySelector('#auth-name')).toBeNull();

    buttonByText('Crear cuenta').click();
    fixture.detectChanges();
    expect(host().querySelector<HTMLInputElement>('#auth-name')?.value).toBe('');
    expect(host().querySelector<HTMLInputElement>('#auth-email')?.value).toBe('ana@example.com');
  });

  it('los accesos sociales y recuperación informan que estarán disponibles próximamente', async () => {
    await openModal();

    buttonByText('Google').click();
    expect(toast.toasts()[0]).toMatchObject({
      type: 'info',
      message: 'Continuar con Google',
      detail: 'Disponible próximamente en la tienda real.',
    });

    buttonByText('Apple').click();
    expect(toast.toasts()[1]).toMatchObject({
      type: 'info',
      message: 'Continuar con Apple',
      detail: 'Disponible próximamente en la tienda real.',
    });

    buttonByText('¿Olvidaste tu clave?').click();
    expect(toast.toasts()[2]).toMatchObject({
      type: 'info',
      message: 'Continuar con recuperación de contraseña',
    });
    expect(closedCount).toBe(0);
  });
});
