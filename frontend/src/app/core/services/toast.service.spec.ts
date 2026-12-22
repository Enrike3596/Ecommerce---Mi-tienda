import { TestBed } from '@angular/core/testing';
import { ToastService } from './toast.service';

describe('ToastService', () => {
  let service: ToastService;

  beforeEach(() => {
    vi.useFakeTimers();
    TestBed.configureTestingModule({});
    service = TestBed.inject(ToastService);
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('muestra notificaciones con id incremental y tipo por defecto success', () => {
    service.show('Primera');
    service.show('Segunda', 'error', 'Detalle de error');
    service.show('Tercera', 'info');

    expect(service.toasts()).toEqual([
      { id: 1, message: 'Primera', detail: undefined, type: 'success' },
      { id: 2, message: 'Segunda', detail: 'Detalle de error', type: 'error' },
      { id: 3, message: 'Tercera', detail: undefined, type: 'info' },
    ]);
  });

  it('conserva como máximo las últimas cuatro notificaciones', () => {
    for (let i = 1; i <= 6; i++) service.show(`Toast ${i}`);

    expect(service.toasts().map((toast) => toast.id)).toEqual([3, 4, 5, 6]);
    expect(service.toasts().map((toast) => toast.message)).toEqual([
      'Toast 3',
      'Toast 4',
      'Toast 5',
      'Toast 6',
    ]);
  });

  it('dismiss elimina solo la notificación indicada', () => {
    service.show('A');
    service.show('B');

    service.dismiss(1);

    expect(service.toasts().map((toast) => toast.id)).toEqual([2]);
  });

  it('dismiss de un id inexistente no altera la lista', () => {
    service.show('A');
    service.dismiss(999);
    expect(service.toasts()).toHaveLength(1);
  });

  it('cierra automáticamente cada notificación a los 4200 ms', () => {
    service.show('A');
    service.show('B');

    vi.advanceTimersByTime(4199);
    expect(service.toasts()).toHaveLength(2);

    vi.advanceTimersByTime(1);
    expect(service.toasts()).toEqual([]);
  });

  it('un cierre manual temprano no impide que el temporizador cierre las demás', () => {
    service.show('A');
    service.show('B');
    service.dismiss(1);

    vi.advanceTimersByTime(4200);
    expect(service.toasts()).toEqual([]);
  });
});
