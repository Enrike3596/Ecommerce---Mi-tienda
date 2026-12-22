import { Component, effect, HostListener, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ToastService } from '../../core/services/toast.service';

type AuthMode = 'login' | 'register';

@Component({
  selector: 'app-auth-modal',
  imports: [ReactiveFormsModule],
  templateUrl: './auth-modal.component.html',
})
export class AuthModalComponent {
  readonly open = input(false);
  readonly closed = output<void>();

  private readonly fb = inject(FormBuilder);
  private readonly toast = inject(ToastService);

  protected readonly mode = signal<AuthMode>('login');
  protected readonly showPassword = signal(false);

  protected readonly form = this.fb.nonNullable.group({
    name: [''],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    remember: [true],
  });

  constructor() {
    effect((onCleanup) => {
      const isOpen = this.open();
      document.body.style.overflow = isOpen ? 'hidden' : '';
      onCleanup(() => {
        document.body.style.overflow = '';
      });
    });
  }

  @HostListener('document:keydown.escape')
  protected onEscape(): void {
    if (this.open()) this.close();
  }

  protected close(): void {
    this.closed.emit();
  }

  protected switchMode(mode: AuthMode): void {
    this.mode.set(mode);
    this.form.controls.name.reset('');
  }

  protected togglePassword(): void {
    this.showPassword.update((visible) => !visible);
  }

  protected invalid(control: 'name' | 'email' | 'password'): boolean {
    const field = this.form.controls[control];
    return field.invalid && (field.touched || field.dirty);
  }

  protected submit(): void {
    if (this.mode() === 'register' && !this.form.controls.name.value.trim()) {
      this.form.controls.name.markAsTouched();
      this.toast.show('Cuéntanos tu nombre', 'error', 'Es necesario para crear tu cuenta.');
      return;
    }

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.toast.show(
      this.mode() === 'login' ? 'Bienvenido de nuevo' : 'Tu cuenta fue creada',
      'success',
      'Demostración: no se enviaron datos a ningún servidor.',
    );
    this.form.reset({ name: '', email: '', password: '', remember: true });
    this.close();
  }

  protected social(provider: string): void {
    this.toast.show(`Continuar con ${provider}`, 'info', 'Disponible próximamente en la tienda real.');
  }
}
