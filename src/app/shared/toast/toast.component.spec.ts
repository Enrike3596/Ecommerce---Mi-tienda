import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ToastService } from '../../core/services/toast.service';
import { ToastComponent } from './toast.component';

describe('ToastComponent', () => {
  let fixture: ComponentFixture<ToastComponent>;
  let service: ToastService;

  beforeEach(async () => {
    vi.useFakeTimers();
    await TestBed.configureTestingModule({
      imports: [ToastComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(ToastComponent);
    service = TestBed.inject(ToastService);
    fixture.detectChanges();
  });

  afterEach(() => {
    fixture.destroy();
    vi.useRealTimers();
  });

  const host = () => fixture.nativeElement as HTMLElement;

  it('no muestra notificaciones cuando el servicio está vacío', () => {
    expect(host().querySelectorAll('[role="status"]')).toHaveLength(0);
    expect(host().querySelector('[aria-live="polite"]')).toBeTruthy();
  });

  it('renderiza mensaje, detalle, icono de éxito y botón de cierre', () => {
    service.show('Producto añadido', 'success', 'Talla S · Blanco');
    fixture.detectChanges();

    const toast = host().querySelector<HTMLElement>('[role="status"]')!;
    expect(toast.textContent).toContain('Producto añadido');
    expect(toast.textContent).toContain('Talla S · Blanco');
    expect(toast.querySelector('span')?.className).toContain('bg-emerald-500/10');
    expect(toast.querySelector('svg path')?.getAttribute('d')).toContain('m5 13 4 4L19 7');
    expect(toast.querySelector('button[aria-label="Cerrar notificación"]')).toBeTruthy();
  });

  it('diferencia los toast de error e información y omite el detalle vacío', () => {
    service.show('Error de envío', 'error');
    service.show('Información', 'info', 'Detalle informativo');
    fixture.detectChanges();

    const toasts = Array.from(host().querySelectorAll<HTMLElement>('[role="status"]'));
    expect(toasts).toHaveLength(2);

    expect(toasts[0].textContent).toContain('Error de envío');
    expect(toasts[0].querySelectorAll('p')).toHaveLength(1);
    expect(toasts[0].querySelector('span')?.className).toContain('bg-rose-500/10');

    expect(toasts[1].textContent).toContain('Información');
    expect(toasts[1].textContent).toContain('Detalle informativo');
    expect(toasts[1].querySelector('span')?.className).toContain('bg-ocean-500/10');
  });

  it('cierra una notificación con el botón y desaparece del DOM', () => {
    service.show('Primera');
    service.show('Segunda');
    fixture.detectChanges();
    expect(host().querySelectorAll('[role="status"]')).toHaveLength(2);

    host().querySelector<HTMLButtonElement>('[role="status"] button')!.click();
    fixture.detectChanges();

    const remaining = Array.from(host().querySelectorAll<HTMLElement>('[role="status"]'));
    expect(remaining).toHaveLength(1);
    expect(remaining[0].textContent).toContain('Segunda');
  });

  it('desaparece automáticamente a los 4200 ms', () => {
    service.show('Temporal');
    fixture.detectChanges();
    expect(host().querySelectorAll('[role="status"]')).toHaveLength(1);

    vi.advanceTimersByTime(4200);
    fixture.detectChanges();
    expect(host().querySelectorAll('[role="status"]')).toHaveLength(0);
  });
});
