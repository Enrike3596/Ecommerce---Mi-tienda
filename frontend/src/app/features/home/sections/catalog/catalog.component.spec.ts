import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { ProductCardComponent } from '../../../../shared/product-card/product-card.component';
import { ShopStore } from '../../../../core/services/shop.store';
import { CatalogComponent } from './catalog.component';

describe('CatalogComponent', () => {
  let fixture: ComponentFixture<CatalogComponent>;
  let shop: ShopStore;

  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [CatalogComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(CatalogComponent);
    shop = TestBed.inject(ShopStore);
    fixture.detectChanges();
  });

  afterEach(() => {
    localStorage.clear();
  });

  const host = () => fixture.nativeElement as HTMLElement;

  function names(): string[] {
    return fixture.debugElement
      .queryAll(By.directive(ProductCardComponent))
      .map((de) => de.componentInstance.product().name);
  }

  function buttonByText(text: string): HTMLButtonElement {
    const button = Array.from(host().querySelectorAll('button')).find(
      (el) => el.textContent?.trim() === text,
    );
    if (!button) throw new Error(`No se encontró el botón "${text}"`);
    return button;
  }

  function search(value: string): void {
    const input = host().querySelector<HTMLInputElement>('input[type="search"]')!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
  }

  it('muestra las 15 piezas y el contador inicial', () => {
    expect(names()).toHaveLength(15);
    expect(host().textContent).toContain('15');
    expect(host().textContent).toContain('piezas encontradas');
    expect(shop.query()).toBe('');
  });

  it('filtra por categoría y actualiza el contador y el estado visual', () => {
    buttonByText('Mujer').click();
    fixture.detectChanges();

    expect(shop.category()).toBe('mujer');
    expect(names()).toHaveLength(4);
    expect(host().textContent).toContain('4');
    expect(host().textContent).toContain('piezas encontradas');
    expect(buttonByText('Mujer').className).toContain('bg-ink-500');
    expect(host().textContent).toContain('Limpiar filtros');

    buttonByText('Todo').click();
    fixture.detectChanges();
    expect(shop.category()).toBe('todos');
    expect(names()).toHaveLength(15);
  });

  it('la búsqueda filtra por texto y muestra el término en el contador', () => {
    search('lino');

    expect(shop.query()).toBe('lino');
    expect(names()).toEqual(['Camiseta Marea', 'Camisa Lino']);
    expect(host().textContent).toContain('2');
    expect(host().textContent).toContain('para “lino”');
  });

  it('usa singular cuando hay una sola coincidencia', () => {
    search('gafas');

    expect(names()).toEqual(['Gafas Solaris']);
    expect(host().textContent).toContain('1');
    expect(host().textContent).toContain('pieza encontrada');
    expect(host().textContent).not.toContain('piezas encontradas');
  });

  it('muestra el estado vacío y permite limpiar filtros desde ahí', () => {
    search('zzzz');

    expect(names()).toEqual([]);
    expect(host().textContent).toContain('No encontramos esa pieza');

    buttonByText('Ver toda la colección').click();
    fixture.detectChanges();

    expect(shop.query()).toBe('');
    expect(names()).toHaveLength(15);
    const input = host().querySelector<HTMLInputElement>('input[type="search"]')!;
    expect(input.value).toBe('');
  });

  it('abre el panel de filtros y filtra por talla', () => {
    expect(host().querySelector('#filter-size')).toBeNull();

    buttonByText('Filtros').click();
    fixture.detectChanges();
    const sizeSelect = host().querySelector<HTMLSelectElement>('#filter-size')!;
    expect(sizeSelect).toBeTruthy();
    expect(sizeSelect.value).toBe('todas');

    sizeSelect.value = 'XL';
    sizeSelect.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    expect(shop.size()).toBe('XL');
    expect(names().sort()).toEqual(
      ['Camiseta Costa', 'Hoodie Bruma', 'Chaqueta Viento', 'Camisa Lino'].sort(),
    );
    expect(host().textContent).toContain('4');
  });

  it('filtra por precio máximo y limita el rango inferior a resultados vacíos', () => {
    buttonByText('Filtros').click();
    fixture.detectChanges();
    const priceInput = host().querySelector<HTMLInputElement>('#filter-price')!;

    priceInput.value = '200000';
    priceInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    expect(shop.maxPrice()).toBe(200000);
    expect(names().sort()).toEqual(
      ['Camiseta Costa', 'Camiseta Marea', 'Camisa Lino', 'Gafas Solaris', 'Gorra Bruma'].sort(),
    );

    priceInput.value = '50000';
    priceInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    expect(shop.maxPrice()).toBe(50000);
    expect(names()).toEqual([]);
    expect(host().textContent).toContain('No encontramos esa pieza');
  });

  it('filtra solo novedades y las limpia junto con el resto de filtros', () => {
    buttonByText('Filtros').click();
    fixture.detectChanges();
    const newCheckbox = host().querySelector<HTMLInputElement>('input[type="checkbox"]')!;

    newCheckbox.click();
    fixture.detectChanges();

    expect(names().sort()).toEqual(
      ['Camiseta Marea', 'Hoodie Bruma', 'Vestido Duna', 'Bolso Marea', 'Gorra Bruma'].sort(),
    );

    buttonByText('Limpiar filtros').click();
    fixture.detectChanges();

    expect(names()).toHaveLength(15);
    expect(shop.hasActiveFilters()).toBe(false);
    expect(
      Array.from(host().querySelectorAll<HTMLInputElement>('input[type="checkbox"]')).every(
        (checkbox) => !checkbox.checked,
      ),
    ).toBe(true);
  });

  it('refleja el filtro de novedades compartido y lo limpia con el resto de filtros', () => {
    const tienda = host().querySelector<HTMLElement>('#tienda')!;
    const scrollIntoView = vi.fn();
    Object.defineProperty(tienda, 'scrollIntoView', { value: scrollIntoView, configurable: true });

    shop.goToNewArrivals();
    fixture.detectChanges();

    expect(scrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth', block: 'start' });

    expect(names().sort()).toEqual(
      ['Camiseta Marea', 'Hoodie Bruma', 'Vestido Duna', 'Bolso Marea', 'Gorra Bruma'].sort(),
    );
    expect(host().textContent).toContain('Limpiar filtros');

    buttonByText('Limpiar filtros').click();
    fixture.detectChanges();
    expect(shop.onlyNew()).toBe(false);
    expect(names()).toHaveLength(15);
  });

  it('ordena por precio ascendente, descendente, valoración y novedades', () => {
    const sortSelect = host().querySelector<HTMLSelectElement>(
      'select[aria-label="Ordenar productos"]',
    )!;

    sortSelect.value = 'precio-asc';
    sortSelect.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(shop.sort()).toBe('precio-asc');
    expect(names()[0]).toBe('Gorra Bruma');
    expect(names()[names().length - 1]).toBe('Abrigo Norte');

    sortSelect.value = 'precio-desc';
    sortSelect.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(names()[0]).toBe('Abrigo Norte');
    expect(names()[names().length - 1]).toBe('Gorra Bruma');

    sortSelect.value = 'rating';
    sortSelect.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(names().slice(0, 2)).toEqual(['Abrigo Norte', 'Hoodie Bruma']);

    sortSelect.value = 'nuevos';
    sortSelect.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(names().slice(0, 2)).toEqual(['Hoodie Bruma', 'Bolso Marea']);

    sortSelect.value = 'destacados';
    sortSelect.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(shop.sort()).toBe('destacados');
    expect(names()).toHaveLength(15);
  });
});
