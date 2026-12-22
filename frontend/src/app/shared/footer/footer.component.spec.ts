import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ShopStore } from '../../core/services/shop.store';
import { ToastService } from '../../core/services/toast.service';
import { FooterComponent } from './footer.component';

describe('FooterComponent', () => {
  let fixture: ComponentFixture<FooterComponent>;
  let toast: ToastService;
  let shop: ShopStore;
  let tienda: HTMLDivElement;
  let scrollIntoView: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    localStorage.clear();
    tienda = document.createElement('div');
    tienda.id = 'tienda';
    scrollIntoView = vi.fn();
    Object.defineProperty(tienda, 'scrollIntoView', {
      value: scrollIntoView,
      configurable: true,
    });
    document.body.appendChild(tienda);

    await TestBed.configureTestingModule({
      imports: [FooterComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(FooterComponent);
    toast = TestBed.inject(ToastService);
    shop = TestBed.inject(ShopStore);
    fixture.detectChanges();
  });

  afterEach(() => {
    tienda.remove();
    localStorage.clear();
  });

  const host = () => fixture.nativeElement as HTMLElement;

  function typeEmail(value: string): void {
    const input = host().querySelector<HTMLInputElement>('#newsletter-email')!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  function submitNewsletter(): void {
    fixture.detectChanges();
    const form = host().querySelector('form')!;
    form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();
  }

  it('muestra el año actual, métodos de pago y ubicación', () => {
    const text = host().textContent ?? '';
    expect(text).toContain(`© ${new Date().getFullYear()} MAREA Atelier`);
    const payments = Array.from(host().querySelectorAll<HTMLImageElement>('img[title]'));
    expect(payments.map((img) => img.title)).toEqual([
      'Visa',
      'Mastercard',
      'PSE',
      'Nequi',
      'Efecty',
    ]);
    expect(host().querySelector('iframe')?.getAttribute('title')).toContain(
      'Ubicación de MAREA Atelier',
    );
  });

  it('rechaza un correo vacío o inválido en el newsletter', () => {
    submitNewsletter();
    expect(toast.toasts()).toHaveLength(1);
    expect(toast.toasts()[0]).toMatchObject({
      type: 'error',
      message: 'Correo no válido',
    });

    typeEmail('foo@bar');
    submitNewsletter();
    expect(toast.toasts()).toHaveLength(2);
    expect(toast.toasts()[1].type).toBe('error');

    typeEmail('ana@example');
    submitNewsletter();
    expect(toast.toasts()).toHaveLength(3);
    expect(toast.toasts()[2].type).toBe('error');
    expect(host().querySelector<HTMLInputElement>('#newsletter-email')?.value).toBe('ana@example');
  });

  it('acepta un correo válido, muestra aviso de demostración y limpia el campo', () => {
    typeEmail('  ana@example.com  ');
    submitNewsletter();

    expect(toast.toasts()).toHaveLength(1);
    expect(toast.toasts()[0]).toMatchObject({
      type: 'success',
      message: 'Suscripción de demostración',
    });
    expect(toast.toasts()[0].detail).toContain('Demostración: no se enviaron datos a ningún servidor');
    expect(host().querySelector<HTMLInputElement>('#newsletter-email')?.value).toBe('');
  });

  it('indica que el newsletter es demostrativo y asocia su etiqueta al campo', () => {
    const input = host().querySelector<HTMLInputElement>('#newsletter-email')!;
    const label = host().querySelector<HTMLLabelElement>('label[for="newsletter-email"]')!;
    expect(label.textContent).toContain('Únete al círculo MAREA');
    expect(host().textContent).toContain('Demostración: este formulario no envía datos a ningún servidor.');
    expect(input.getAttribute('aria-label')).toBeNull();
  });

  it('selecciona categorías desde los enlaces de tienda y hace scroll al catálogo', () => {
    const buttonByText = (text: string) =>
      Array.from(host().querySelectorAll('button')).find(
        (button) => button.textContent?.trim() === text,
      )!;

    buttonByText('Hombre').click();
    fixture.detectChanges();
    expect(shop.category()).toBe('hombre');
    expect(shop.onlyNew()).toBe(false);
    expect(scrollIntoView).toHaveBeenLastCalledWith({ behavior: 'smooth', block: 'start' });

    buttonByText('Accesorios').click();
    fixture.detectChanges();
    expect(shop.category()).toBe('accesorios');

    buttonByText('Abrigos').click();
    fixture.detectChanges();
    expect(shop.category()).toBe('abrigos');
  });

  it('Novedades activa el filtro de novedades real y limpia el resto de filtros', () => {
    const buttonByText = (text: string) =>
      Array.from(host().querySelectorAll('button')).find(
        (button) => button.textContent?.trim() === text,
      )!;

    shop.query.set('lino');
    shop.setCategory('hombre');
    shop.size.set('XL');
    shop.maxPrice.set(200000);
    shop.sort.set('rating');

    buttonByText('Novedades').click();
    fixture.detectChanges();

    expect(shop.onlyNew()).toBe(true);
    expect(shop.query()).toBe('');
    expect(shop.category()).toBe('todos');
    expect(shop.size()).toBe('todas');
    expect(shop.sort()).toBe('destacados');
    expect(shop.hasActiveFilters()).toBe(true);
    expect(scrollIntoView).toHaveBeenLastCalledWith({ behavior: 'smooth', block: 'start' });
  });
});
