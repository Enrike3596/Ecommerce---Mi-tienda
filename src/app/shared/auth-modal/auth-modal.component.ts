import { Component, effect, HostListener, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ToastService } from '../../core/services/toast.service';
import { FocusTrapDirective } from '../focus-trap/focus-trap.directive';

type AuthMode = 'login' | 'register';

@Component({
  selector: 'app-auth-modal',
  imports: [ReactiveFormsModule, FocusTrapDirective],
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
    effect(() => {
      if (this.open()) this.resetForm();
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
    this.applyNameValidators(mode);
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
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.toast.show(
      this.mode() === 'login' ? 'Sesión de demostración' : 'Cuenta de demostración creada',
      'success',
      'Demostración: no se enviaron datos a ningún servidor.',
    );
    this.resetForm();
    this.close();
  }

  protected social(provider: string): void {
    this.toast.show(`Continuar con ${provider}`, 'info', 'Disponible próximamente en la tienda real.');
  }

  private resetForm(): void {
    this.mode.set('login');
    this.showPassword.set(false);
    this.applyNameValidators('login');
    this.form.reset({ name: '', email: '', password: '', remember: true });
  }

  private applyNameValidators(mode: AuthMode): void {
    const control = this.form.controls.name;
    control.setValidators(
      mode === 'register' ? [Validators.required, Validators.minLength(2)] : [],
    );
    control.updateValueAndValidity({ emitEvent: false });
  }
}
