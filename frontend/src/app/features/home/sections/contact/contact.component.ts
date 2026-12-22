import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ToastService } from '../../../../core/services/toast.service';

@Component({
  selector: 'app-contact',
  imports: [ReactiveFormsModule],
  templateUrl: './contact.component.html',
})
export class ContactComponent {
  private readonly fb = inject(FormBuilder);
  private readonly toast = inject(ToastService);

  protected readonly sending = signal(false);
  protected readonly sent = signal(false);

  protected readonly subjects = [
    'Consulta general',
    'Estado de mi pedido',
    'Cambio o devolución',
    'Asesoría de estilo',
    'Compras mayoristas',
    'Prensa y colaboraciones',
  ];

  protected readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    email: ['', [Validators.required, Validators.email]],
    phone: [''],
    subject: ['Consulta general'],
    message: ['', [Validators.required, Validators.minLength(10)]],
    privacy: [false, Validators.requiredTrue],
  });

  protected invalid(control: 'name' | 'email' | 'message' | 'privacy'): boolean {
    const field = this.form.controls[control];
    return field.invalid && (field.touched || field.dirty);
  }

  protected submit(): void {
    if (this.sending()) return;

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.toast.show(
        'Revisa los campos',
        'error',
        'Completa tu nombre, un correo válido y el mensaje para poder ayudarte.',
      );
      return;
    }

    this.sending.set(true);
    setTimeout(() => {
      this.sending.set(false);
      this.sent.set(true);
      this.toast.show(
        'Mensaje de demostración',
        'success',
        'Demostración: no se enviaron datos a ningún servidor.',
      );
      this.form.reset({
        name: '',
        email: '',
        phone: '',
        subject: 'Consulta general',
        message: '',
        privacy: false,
      });
    }, 1000);
  }
}
