import { ScrollLockService } from './scroll-lock.service';

describe('ScrollLockService', () => {
  let service: ScrollLockService;

  beforeEach(() => {
    service = new ScrollLockService();
    document.body.style.overflow = '';
  });

  afterEach(() => {
    document.body.style.overflow = '';
  });

  it('bloquea el scroll mientras exista al menos un propietario', () => {
    expect(service.isLocked()).toBe(false);
    expect(document.body.style.overflow).toBe('');

    service.lock('a');
    expect(service.isLocked()).toBe(true);
    expect(document.body.style.overflow).toBe('hidden');

    service.lock('b');
    service.unlock('a');
    expect(service.isLocked()).toBe(true);
    expect(document.body.style.overflow).toBe('hidden');

    service.unlock('b');
    expect(service.isLocked()).toBe(false);
    expect(document.body.style.overflow).toBe('');
  });

  it('conserva y restaura el overflow inline previo del body', () => {
    document.body.style.overflow = 'scroll';

    service.lock('a');
    expect(document.body.style.overflow).toBe('hidden');

    service.lock('b');
    service.unlock('a');
    expect(document.body.style.overflow).toBe('hidden');

    service.unlock('b');
    expect(service.isLocked()).toBe(false);
    expect(document.body.style.overflow).toBe('scroll');
  });

  it('es idempotente por propietario e ignora desbloqueos no registrados', () => {
    service.lock('a');
    service.lock('a');
    service.unlock('a');
    expect(service.isLocked()).toBe(false);
    expect(document.body.style.overflow).toBe('');

    service.unlock('inexistente');
    expect(service.isLocked()).toBe(false);
    expect(document.body.style.overflow).toBe('');
  });

  it('no sobrescribe el overflow inline ajeno al desbloquear un propietario no registrado', () => {
    document.body.style.overflow = 'scroll';

    service.unlock('inexistente');

    expect(service.isLocked()).toBe(false);
    expect(document.body.style.overflow).toBe('scroll');
  });
});
