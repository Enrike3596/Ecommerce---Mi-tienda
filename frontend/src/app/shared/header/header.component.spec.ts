import { ComponentFixture, DeferBlockState, TestBed } from '@angular/core/testing';
import { PRODUCTS } from '../../core/data/products.data';
import { CartService } from '../../core/services/cart.service';
import { ShopStore } from '../../core/services/shop.store';
import { ThemeService } from '../../core/services/theme.service';
import { HeaderComponent } from './header.component';

describe('HeaderComponent', () => {
  let fixture: ComponentFixture<HeaderComponent>;
  let cart: CartService;
  let shop: ShopStore;
  let theme: ThemeService;
  let tienda: HTMLDivElement;
  let scrollIntoView: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    localStorage.clear();
    localStorage.setItem('marea-theme', 'light');
    document.documentElement.classList.remove('dark');
    document.documentElement.style.colorScheme = '';

    tienda = document.createElement('div');
    tienda.id = 'tienda';
    scrollIntoView = vi.fn();
    Object.defineProperty(tienda, 'scrollIntoView', {
      value: scrollIntoView,
      configurable: true,
    });
    document.body.appendChild(tienda);

    await TestBed.configureTestingModule({
      imports: [HeaderComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(HeaderComponent);
    cart = TestBed.inject(CartService);
    shop = TestBed.inject(ShopStore);
    theme = TestBed.inject(ThemeService);
    fixture.detectChanges();
  });

  afterEach(() => {
    fixture.destroy();
    tienda.remove();
    localStorage.clear();
    document.documentElement.classList.remove('dark');
    document.documentElement.style.colorScheme = '';
    document.body.style.overflow = '';
  });

  const host = () => fixture.nativeElement as HTMLElement;

  function buttonByLabel(label: string): HTMLButtonElement {
    const button = host().querySelector<HTMLButtonElement>(`button[aria-label="${label}"]`);
    if (!button) throw new Error(`No se encontró el botón con aria-label "${label}"`);
    return button;
  }

  function buttonByText(text: string): HTMLButtonElement {
    const button = Array.from(host().querySelectorAll('button')).find(
      (el) => el.textContent?.trim() === text,
    );
    if (!button) throw new Error(`No se encontró el botón "${text}"`);
    return button;
  }

  function searchInput(): HTMLInputElement {
    return host().querySelector<HTMLInputElement>(
      'input[type="search"][placeholder^="Busca prendas"]',
    )!;
  }

  function openSearch(): void {
    buttonByLabel('Buscar productos').click();
    fixture.detectChanges();
  }

  function typeSearch(value: string): void {
    const input = searchInput();
    input.value = value;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
  }

  it('muestra anuncios, navegación principal y categorías del menú desplegable', () => {
    const text = host().textContent ?? '';
    expect(text).toContain('Envío gratis en pedidos superiores a $500.000');
    expect(text).toContain('Nueva colección SS26 · series limitadas');
    expect(text).toContain('Devoluciones sin costo durante 30 días');
    expect(text).toContain('Pago seguro · cuotas sin interés');

    const links = Array.from(host().querySelectorAll<HTMLAnchorElement>('nav a')).map((a) =>
      a.textContent?.trim(),
    );
    expect(links).toEqual(expect.arrayContaining(['Inicio', 'Tienda', 'Nosotros', 'Opiniones', 'Contacto']));
    expect(host().querySelector('a[href="#inicio"]')).toBeTruthy();
    expect(host().querySelector('a[href="#tienda"]')).toBeTruthy();
    expect(host().querySelector('a[href="#contacto"]')).toBeTruthy();

    const colecciones = buttonByText('Colecciones');
    expect(colecciones.getAttribute('aria-haspopup')).toBe('true');
    expect(colecciones.getAttribute('aria-expanded')).toBe('false');
    expect(host().querySelector('#collections-menu')).toBeNull();

    colecciones.click();
    fixture.detectChanges();
    expect(colecciones.getAttribute('aria-expanded')).toBe('true');

    const categoryLinks = Array.from(
      host().querySelectorAll<HTMLAnchorElement>('nav a[href="#tienda"]'),
    ).filter((a) => a.textContent?.includes('Mujer') || a.textContent?.includes('Hombre'));
    expect(categoryLinks.length).toBeGreaterThanOrEqual(2);
    expect(categoryLinks.some((a) => a.textContent?.includes('Mujer'))).toBe(true);
    expect(categoryLinks.some((a) => a.textContent?.includes('Hombre'))).toBe(true);
  });

  it('selecciona una categoría desde el desplegable de Colecciones y cierra el menú', () => {
    buttonByText('Colecciones').click();
    fixture.detectChanges();

    const link = Array.from(host().querySelectorAll<HTMLAnchorElement>('nav a[href="#tienda"]')).find(
      (a) => a.textContent?.includes('Accesorios'),
    )!;
    link.click();
    fixture.detectChanges();

    expect(shop.category()).toBe('accesorios');
    expect(host().querySelector('#collections-menu')).toBeNull();
    expect(buttonByText('Colecciones').getAttribute('aria-expanded')).toBe('false');
    expect(scrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth', block: 'start' });
  });

  it('abre y cierra Colecciones con Escape devolviendo el foco, y con clic fuera', () => {
    const trigger = buttonByText('Colecciones');
    trigger.click();
    fixture.detectChanges();
    expect(host().querySelector('#collections-menu')).toBeTruthy();

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();
    expect(host().querySelector('#collections-menu')).toBeNull();
    expect(trigger.getAttribute('aria-expanded')).toBe('false');
    expect(document.activeElement).toBe(trigger);

    trigger.click();
    fixture.detectChanges();
    document.body.dispatchEvent(new MouseEvent('click', { bubbles: true }));
    fixture.detectChanges();
    expect(host().querySelector('#collections-menu')).toBeNull();
    expect(trigger.getAttribute('aria-expanded')).toBe('false');
  });

  it('abre la búsqueda, muestra sugerencias y abre la vista rápida sin dejar el término', () => {
    openSearch();

    const toggle = buttonByLabel('Cerrar búsqueda');
    expect(toggle.getAttribute('aria-expanded')).toBe('true');
    expect(searchInput().value).toBe('');

    typeSearch('lino');

    const suggestion = Array.from(host().querySelectorAll<HTMLButtonElement>('button')).find(
      (button) => button.textContent?.includes('Camiseta Marea') && button.textContent?.includes('$ 139.900'),
    )!;
    expect(suggestion).toBeTruthy();

    suggestion.click();
    fixture.detectChanges();

    expect(shop.selectedProduct()?.id).toBe('camiseta-marea');
    expect(host().querySelector('input[type="search"]')).toBeNull();

    openSearch();
    expect(searchInput().value).toBe('');
  });

  it('muestra estado sin resultados y lista búsquedas populares cuando hay menos de dos caracteres', () => {
    openSearch();
    typeSearch('zzzz');

    expect(host().textContent).toContain('Sin resultados para “zzzz”');

    typeSearch('l');
    expect(host().textContent).toContain('Búsquedas populares');
    expect(host().textContent).not.toContain('Sin resultados para');

    buttonByText('Lino').click();
    fixture.detectChanges();

    expect(shop.query()).toBe('Lino');
    expect(scrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth', block: 'start' });
    expect(host().querySelector('input[type="search"]')).toBeNull();
  });

  it('envía la búsqueda con Enter y con Ver todos los resultados', () => {
    openSearch();
    typeSearch('denim');

    const input = searchInput();
    input.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', bubbles: true }));
    fixture.detectChanges();

    expect(shop.query()).toBe('denim');
    expect(scrollIntoView).toHaveBeenCalledTimes(1);
    expect(host().querySelector('input[type="search"]')).toBeNull();

    scrollIntoView.mockClear();
    openSearch();
    typeSearch('  lino  ');
    buttonByText('Ver todos los resultados').click();
    fixture.detectChanges();

    expect(shop.query()).toBe('lino');
    expect(scrollIntoView).toHaveBeenCalledTimes(1);
  });

  it('muestra el contador del carrito en la etiqueta accesible y en el badge', () => {
    expect(buttonByLabel('Abrir carrito, 0 artículos')).toBeTruthy();
    expect(host().querySelector('button[aria-label^="Abrir carrito"] span')).toBeNull();

    cart.add(PRODUCTS[0], 'S', 'Blanco', 2);
    fixture.detectChanges();

    const cartButton = buttonByLabel('Abrir carrito, 2 artículos');
    expect(cartButton.querySelector('span')?.textContent?.trim()).toBe('2');

    cartButton.click();
    expect(cart.isOpen()).toBe(true);
  });

  it('alterna el tema claro/oscuro desde el header', () => {
    expect(theme.theme()).toBe('light');
    expect(buttonByLabel('Activar modo oscuro')).toBeTruthy();

    buttonByLabel('Activar modo oscuro').click();
    fixture.detectChanges();

    expect(theme.theme()).toBe('dark');
    expect(document.documentElement.classList.contains('dark')).toBe(true);
    expect(localStorage.getItem('marea-theme')).toBe('dark');
    expect(buttonByLabel('Activar modo claro')).toBeTruthy();

    buttonByLabel('Activar modo claro').click();
    fixture.detectChanges();
    expect(theme.theme()).toBe('light');
    expect(document.documentElement.classList.contains('dark')).toBe(false);
  });

  it('abre el menú móvil y selecciona una categoría cerrando el menú', () => {
    const menuButton = buttonByLabel('Abrir menú');
    expect(menuButton.getAttribute('aria-expanded')).toBe('false');

    menuButton.click();
    fixture.detectChanges();

    expect(buttonByLabel('Cerrar menú').getAttribute('aria-expanded')).toBe('true');
    const mobileNav = host().querySelector('nav[aria-label="Navegación móvil"]');
    expect(mobileNav).toBeTruthy();
    expect(mobileNav?.textContent).toContain('Inicio');
    expect(mobileNav?.textContent).toContain('Contacto');

    const mujerChip = Array.from(host().querySelectorAll<HTMLButtonElement>('button')).find(
      (button) => button.textContent?.trim() === 'Mujer',
    )!;
    expect(mujerChip).toBeTruthy();
    mujerChip.click();
    fixture.detectChanges();

    expect(shop.category()).toBe('mujer');
    expect(scrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth', block: 'start' });
    expect(host().querySelector('nav[aria-label="Navegación móvil"]')).toBeNull();
    expect(buttonByLabel('Abrir menú').getAttribute('aria-expanded')).toBe('false');
  });

  it('da un nombre accesible a los buscadores de escritorio y móvil', () => {
    openSearch();
    expect(searchInput().getAttribute('aria-label')).toBe('Buscar productos');

    buttonByLabel('Cerrar búsqueda').click();
    fixture.detectChanges();
    buttonByLabel('Abrir menú').click();
    fixture.detectChanges();

    const mobileSearch = host().querySelector<HTMLInputElement>(
      'input[placeholder^="Buscar en MAREA"]',
    )!;
    expect(mobileSearch.getAttribute('aria-label')).toBe('Buscar productos');
  });

  it('mantiene excluyentes la búsqueda y el menú móvil', () => {
    buttonByLabel('Abrir menú').click();
    fixture.detectChanges();
    expect(host().querySelector('nav[aria-label="Navegación móvil"]')).toBeTruthy();

    openSearch();
    expect(host().querySelector('nav[aria-label="Navegación móvil"]')).toBeNull();
    expect(searchInput()).toBeTruthy();

    buttonByLabel('Abrir menú').click();
    fixture.detectChanges();
    expect(host().querySelector('input[placeholder^="Busca prendas"]')).toBeNull();
    expect(host().querySelector('nav[aria-label="Navegación móvil"]')).toBeTruthy();
  });

  it('cierra búsqueda y menú móvil con Escape', () => {
    openSearch();
    typeSearch('lino');

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();
    expect(host().querySelector('input[type="search"]')).toBeNull();

    openSearch();
    expect(searchInput().value).toBe('');

    host().querySelector('input[type="search"]')!.dispatchEvent(
      new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }),
    );
    fixture.detectChanges();
    expect(host().querySelector('input[type="search"]')).toBeNull();

    buttonByLabel('Abrir menú').click();
    fixture.detectChanges();
    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();
    expect(host().querySelector('nav[aria-label="Navegación móvil"]')).toBeNull();
  });

  it('abre el modal de cuenta y lo cierra al recibir closed', async () => {
    buttonByLabel('Mi cuenta').click();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const dialog = host().querySelector<HTMLElement>('[role="dialog"]');
    expect(dialog?.getAttribute('aria-label')).toBe('Acceso a tu cuenta');
    expect(host().textContent).toContain('Bienvenido de nuevo');

    dialog!.querySelector<HTMLButtonElement>('button[aria-label="Cerrar"]')!.click();
    fixture.detectChanges();

    expect(host().querySelector('[role="dialog"]')).toBeNull();
  });

  it('muestra estados de carga y error de la cuenta como capa modal y permite cerrarlos', async () => {
    const [block] = await fixture.getDeferBlocks();

    await block.render(DeferBlockState.Loading);
    fixture.detectChanges();
    expect(host().querySelector('[role="dialog"]')).toBeNull();

    buttonByLabel('Mi cuenta').click();
    fixture.detectChanges();

    let dialog = host().querySelector<HTMLElement>('[role="dialog"]');
    let status = dialog?.querySelector<HTMLElement>('[role="status"]');
    expect(dialog?.getAttribute('aria-modal')).toBe('true');
    expect(dialog?.getAttribute('aria-label')).toBe('Cargando tu cuenta');
    expect(status?.textContent).toContain('Cargando tu cuenta…');
    expect(host().querySelector('app-auth-modal')).toBeNull();
    expect(document.body.style.overflow).toBe('hidden');

    const cancel = dialog!.querySelector<HTMLButtonElement>('button')!;
    expect(document.activeElement).toBe(cancel);

    cancel.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();
    expect(host().querySelector('[role="dialog"]')).toBeNull();
    expect(host().querySelector('[role="alert"]')).toBeNull();
    expect(document.body.style.overflow).toBe('');

    await block.render(DeferBlockState.Error);
    buttonByLabel('Mi cuenta').click();
    fixture.detectChanges();

    dialog = host().querySelector<HTMLElement>('[role="dialog"]');
    const alert = dialog?.querySelector<HTMLElement>('[role="alert"]');
    expect(dialog?.getAttribute('aria-modal')).toBe('true');
    expect(dialog?.getAttribute('aria-label')).toBe('Error de cuenta');
    expect(alert?.textContent).toContain('No pudimos cargar tu cuenta.');
    expect(alert?.textContent).toContain('Recarga la página.');
    expect(host().querySelector('app-auth-modal')).toBeNull();
    expect(document.body.style.overflow).toBe('hidden');

    const close = Array.from(dialog!.querySelectorAll('button')).find(
      (button) => button.textContent?.trim() === 'Cerrar',
    )!;
    expect(document.activeElement).toBe(close);

    const tab = new KeyboardEvent('keydown', { key: 'Tab', bubbles: true, cancelable: true });
    close.dispatchEvent(tab);
    expect(tab.defaultPrevented).toBe(true);
    expect(document.activeElement).toBe(close);

    close.click();
    fixture.detectChanges();
    expect(host().querySelector('[role="alert"]')).toBeNull();
    expect(host().querySelector('[role="dialog"]')).toBeNull();
    expect(document.body.style.overflow).toBe('');
  });
});
