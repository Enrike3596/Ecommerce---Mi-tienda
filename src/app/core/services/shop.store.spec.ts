import { TestBed } from '@angular/core/testing';
import { PRODUCTS } from '../data/products.data';
import { MAX_PRICE, MIN_PRICE, ShopStore } from './shop.store';

describe('ShopStore', () => {
  let store: ShopStore;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    store = TestBed.inject(ShopStore);
    document.getElementById('tienda')?.remove();
  });

  afterEach(() => {
    document.getElementById('tienda')?.remove();
  });

  it('expone límites de precio y valores iniciales coherentes', () => {
    expect(MIN_PRICE).toBe(50000);
    expect(MAX_PRICE).toBe(600000);

    expect(store.query()).toBe('');
    expect(store.category()).toBe('todos');
    expect(store.size()).toBe('todas');
    expect(store.maxPrice()).toBe(MAX_PRICE);
    expect(store.sort()).toBe('destacados');
    expect(store.onlyNew()).toBe(false);
    expect(store.selectedProduct()).toBeNull();
    expect(store.hasActiveFilters()).toBe(false);
  });

  it('considera filtros activos cada cambio relevante', () => {
    store.query.set('lino');
    expect(store.hasActiveFilters()).toBe(true);
    store.query.set('   ');
    expect(store.hasActiveFilters()).toBe(false);

    store.setCategory('mujer');
    expect(store.category()).toBe('mujer');
    expect(store.hasActiveFilters()).toBe(true);
    store.category.set('todos');

    store.size.set('M');
    expect(store.hasActiveFilters()).toBe(true);
    store.size.set('todas');

    store.maxPrice.set(200000);
    expect(store.hasActiveFilters()).toBe(true);
    store.maxPrice.set(MAX_PRICE);

    store.sort.set('precio-asc');
    expect(store.hasActiveFilters()).toBe(true);
    store.sort.set('destacados');

    store.onlyNew.set(true);
    expect(store.hasActiveFilters()).toBe(true);
    store.onlyNew.set(false);

    expect(store.hasActiveFilters()).toBe(false);
  });

  it('resetFilters restaura todos los filtros y la búsqueda', () => {
    store.query.set('denim');
    store.setCategory('hombre');
    store.size.set('XL');
    store.maxPrice.set(250000);
    store.sort.set('rating');
    store.onlyNew.set(true);

    store.resetFilters();

    expect(store.query()).toBe('');
    expect(store.category()).toBe('todos');
    expect(store.size()).toBe('todas');
    expect(store.maxPrice()).toBe(MAX_PRICE);
    expect(store.sort()).toBe('destacados');
    expect(store.onlyNew()).toBe(false);
    expect(store.hasActiveFilters()).toBe(false);
  });

  it('goToNewArrivals limpia los filtros, activa novedades y hace scroll al catálogo', () => {
    const section = document.createElement('div');
    section.id = 'tienda';
    const scrollIntoView = vi.fn();
    Object.defineProperty(section, 'scrollIntoView', {
      value: scrollIntoView,
      configurable: true,
    });
    document.body.appendChild(section);

    store.query.set('lino');
    store.setCategory('hombre');
    store.size.set('XL');
    store.maxPrice.set(200000);
    store.sort.set('rating');

    store.goToNewArrivals();

    expect(store.onlyNew()).toBe(true);
    expect(store.query()).toBe('');
    expect(store.category()).toBe('todos');
    expect(store.size()).toBe('todas');
    expect(store.maxPrice()).toBe(MAX_PRICE);
    expect(store.sort()).toBe('destacados');
    expect(scrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth', block: 'start' });
  });

  it('abre y cierra la vista rápida', () => {
    store.openQuickView(PRODUCTS[0]);
    expect(store.selectedProduct()).toBe(PRODUCTS[0]);

    store.closeQuickView();
    expect(store.selectedProduct()).toBeNull();
  });

  it('goToCatalog actualiza la categoría y hace scroll al catálogo si existe', () => {
    const section = document.createElement('div');
    section.id = 'tienda';
    const scrollIntoView = vi.fn();
    Object.defineProperty(section, 'scrollIntoView', {
      value: scrollIntoView,
      configurable: true,
    });
    document.body.appendChild(section);

    store.goToCatalog('abrigos');

    expect(store.category()).toBe('abrigos');
    expect(scrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth', block: 'start' });
  });

  it('goToCatalog sin categoría conserva el filtro actual', () => {
    store.setCategory('calzado');
    expect(() => store.goToCatalog()).not.toThrow();
    expect(store.category()).toBe('calzado');
  });
});
