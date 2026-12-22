import { TestBed } from '@angular/core/testing';
import { CATEGORIES, PRODUCTS } from '../data/products.data';
import { CategoryId } from '../models/product.model';
import { ProductService } from './product.service';

describe('ProductService', () => {
  let service: ProductService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ProductService);
  });

  it('expone el catálogo y las categorías', () => {
    expect(service.all).toBe(PRODUCTS);
    expect(service.categories).toBe(CATEGORIES);
    expect(service.all).toHaveLength(15);
    expect(service.categories).toHaveLength(6);
    expect(new Set(service.all.map((product) => product.id)).size).toBe(15);
  });

  it('todos los productos tienen datos mínimos completos', () => {
    for (const product of service.all) {
      expect(product.images.length).toBeGreaterThan(0);
      expect(product.colors.length).toBeGreaterThan(0);
      expect(product.sizes.length).toBeGreaterThan(0);
      expect(product.price).toBeGreaterThan(0);
      expect(product.rating).toBeGreaterThanOrEqual(0);
      expect(product.rating).toBeLessThanOrEqual(5);
    }
  });

  it('byId devuelve el producto existente o undefined', () => {
    expect(service.byId('camiseta-costa')?.name).toBe('Camiseta Costa');
    expect(service.byId('no-existe')).toBeUndefined();
  });

  it('categoryLabel devuelve la etiqueta conocida o el id como respaldo', () => {
    expect(service.categoryLabel('mujer')).toBe('Mujer');
    expect(service.categoryLabel('accesorios')).toBe('Accesorios');
    expect(service.categoryLabel('desconocida' as CategoryId)).toBe('desconocida');
  });

  describe('search', () => {
    it('devuelve vacío con menos de dos caracteres útiles', () => {
      expect(service.search('')).toEqual([]);
      expect(service.search('   ')).toEqual([]);
      expect(service.search('l')).toEqual([]);
      expect(service.search(' l ')).toEqual([]);
    });

    it('busca sin distinguir mayúsculas en nombre, descripción, categoría y material', () => {
      expect(service.search('CAMISA LINO').map((p) => p.id)).toContain('camisa-lino');
      expect(service.search('merino').map((p) => p.id)).toContain('sueter-alba');
      expect(service.search('calzado').map((p) => p.id)).toEqual([
        'sneakers-horizonte',
        'botines-noche',
      ]);
      expect(service.search('lino').map((p) => p.id)).toEqual([
        'camiseta-marea',
        'camisa-lino',
      ]);
    });

    it('respeta el límite por defecto de 5 resultados y un límite explícito', () => {
      const allMatches = service.search('de', 100);
      expect(allMatches.length).toBeGreaterThan(5);

      const broad = service.search('de');
      expect(broad).toHaveLength(5);
      expect(broad).toEqual(allMatches.slice(0, 5));

      expect(service.search('de', 2)).toHaveLength(2);
      expect(service.search('de', 0)).toEqual([]);
    });

    it('devuelve vacío cuando no hay coincidencias', () => {
      expect(service.search('zzzzzz')).toEqual([]);
    });
  });
});
