import { TestBed } from '@angular/core/testing';
import { PRODUCTS } from '../data/products.data';
import { Product } from '../models/product.model';
import {
  CartService,
  DISCOUNT_RATE,
  DISCOUNT_THRESHOLD,
  SHIPPING_COST,
} from './cart.service';

const STORAGE_KEY = 'marea-cart';

describe('CartService', () => {
  let cart: CartService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({});
    cart = TestBed.inject(CartService);
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('expone las reglas comerciales configuradas', () => {
    expect(DISCOUNT_THRESHOLD).toBe(500000);
    expect(DISCOUNT_RATE).toBe(0.1);
    expect(SHIPPING_COST).toBe(15000);
  });

  it('inicia vacío con todos los totales en cero', () => {
    expect(cart.items()).toEqual([]);
    expect(cart.count()).toBe(0);
    expect(cart.subtotal()).toBe(0);
    expect(cart.hasDiscount()).toBe(false);
    expect(cart.discount()).toBe(0);
    expect(cart.shipping()).toBe(0);
    expect(cart.total()).toBe(0);
    expect(cart.remainingForDiscount()).toBe(DISCOUNT_THRESHOLD);
    expect(cart.discountProgress()).toBe(0);
    expect(cart.isOpen()).toBe(false);
    expect(cart.checkoutOpen()).toBe(false);
  });

  describe('add', () => {
    it('agrega un ítem con su clave compuesta y datos del producto', () => {
      const product = PRODUCTS[0];
      cart.add(product, 'M', 'Negro');

      expect(cart.items()).toHaveLength(1);
      expect(cart.items()[0]).toEqual({
        key: `${product.id}__M__Negro`,
        productId: product.id,
        name: product.name,
        category: product.category,
        price: product.price,
        image: product.images[0],
        size: 'M',
        color: 'Negro',
        quantity: 1,
      });
      expect(cart.count()).toBe(1);
      expect(cart.subtotal()).toBe(product.price);
    });

    it('fusiona líneas con el mismo producto, talla y color', () => {
      const product = PRODUCTS[0];
      cart.add(product, 'S', 'Blanco');
      cart.add(product, 'S', 'Blanco', 2);

      expect(cart.items()).toHaveLength(1);
      expect(cart.items()[0].quantity).toBe(3);
      expect(cart.count()).toBe(3);
    });

    it('mantiene líneas separadas para talla o color distintos', () => {
      const product = PRODUCTS[0];
      cart.add(product, 'S', 'Blanco');
      cart.add(product, 'M', 'Blanco');
      cart.add(product, 'S', 'Negro');

      expect(cart.items()).toHaveLength(3);
      expect(cart.items().map((item) => item.key)).toEqual([
        `${product.id}__S__Blanco`,
        `${product.id}__M__Blanco`,
        `${product.id}__S__Negro`,
      ]);
    });

    it('limita a 99 la cantidad al añadir sobre una línea existente', () => {
      const product = PRODUCTS[0];
      cart.add(product, 'S', 'Blanco', 98);
      cart.add(product, 'S', 'Blanco', 5);

      expect(cart.items()[0].quantity).toBe(99);
    });

    it('ignora cantidades inválidas al añadir una línea nueva o existente', () => {
      const product = PRODUCTS[0];

      for (const invalid of [0, -1, Number.NaN, Number.POSITIVE_INFINITY, Number.NEGATIVE_INFINITY]) {
        cart.add(product, 'S', 'Blanco', invalid);
      }
      expect(cart.items()).toEqual([]);
      expect(cart.count()).toBe(0);

      cart.add(product, 'S', 'Blanco', 2);
      cart.add(product, 'S', 'Blanco', 0);
      cart.add(product, 'S', 'Blanco', -5);
      expect(cart.items()[0].quantity).toBe(2);
    });

    it('normaliza cantidades decimales y limita a 99 una línea nueva', () => {
      const product = PRODUCTS[0];
      cart.add(product, 'S', 'Blanco', 2.9);
      expect(cart.items()[0].quantity).toBe(2);

      cart.add(product, 'M', 'Blanco', 150);
      expect(cart.items()[1].quantity).toBe(99);
    });
  });

  describe('increase / decrease / remove / clear', () => {
    const product = PRODUCTS[0];
    let key: string;

    beforeEach(() => {
      cart.add(product, 'S', 'Blanco', 1);
      key = cart.items()[0].key;
    });

    it('increase suma una unidad y respeta el máximo de 99', () => {
      cart.increase(key);
      expect(cart.items()[0].quantity).toBe(2);

      for (let i = 0; i < 150; i++) cart.increase(key);
      expect(cart.items()[0].quantity).toBe(99);
    });

    it('decrease resta unidades y elimina la línea al llegar a cero', () => {
      cart.increase(key);
      cart.decrease(key);
      expect(cart.items()[0].quantity).toBe(1);

      cart.decrease(key);
      expect(cart.items()).toEqual([]);
      expect(cart.count()).toBe(0);
    });

    it('decrease sobre una clave inexistente no altera el carrito', () => {
      cart.decrease('no-existe');
      expect(cart.items()).toHaveLength(1);
      expect(cart.items()[0].quantity).toBe(1);
    });

    it('remove elimina solo la línea indicada', () => {
      cart.add(product, 'M', 'Blanco', 1);
      const secondKey = `${product.id}__M__Blanco`;
      cart.remove(key);

      expect(cart.items()).toHaveLength(1);
      expect(cart.items()[0].key).toBe(secondKey);
    });

    it('remove de una clave inexistente no altera el carrito', () => {
      cart.remove('no-existe');
      expect(cart.items()).toHaveLength(1);
    });

    it('clear vacía el carrito', () => {
      cart.clear();
      expect(cart.items()).toEqual([]);
      expect(cart.count()).toBe(0);
      expect(cart.total()).toBe(0);
    });
  });

  describe('totales y reglas de descuento/envío', () => {
    it('cobra envío y no aplica descuento por debajo del umbral', () => {
      cart.add(PRODUCTS[0], 'S', 'Blanco', 1); // 129.900

      expect(cart.subtotal()).toBe(129900);
      expect(cart.hasDiscount()).toBe(false);
      expect(cart.discount()).toBe(0);
      expect(cart.shipping()).toBe(15000);
      expect(cart.total()).toBe(144900);
      expect(cart.remainingForDiscount()).toBe(370100);
      expect(cart.discountProgress()).toBeCloseTo(25.98, 2);
    });

    it('justo por debajo del umbral sigue sin descuento', () => {
      const nearThreshold: Product = { ...PRODUCTS[0], price: DISCOUNT_THRESHOLD - 1 };
      cart.add(nearThreshold, 'S', 'Blanco', 1);

      expect(cart.subtotal()).toBe(499999);
      expect(cart.hasDiscount()).toBe(false);
      expect(cart.discount()).toBe(0);
      expect(cart.shipping()).toBe(15000);
      expect(cart.total()).toBe(514999);
      expect(cart.remainingForDiscount()).toBe(1);
    });

    it('aplica 10% de descuento y envío gratis al alcanzar el umbral exacto', () => {
      const exact: Product = { ...PRODUCTS[0], price: DISCOUNT_THRESHOLD };
      cart.add(exact, 'S', 'Blanco', 1);

      expect(cart.subtotal()).toBe(500000);
      expect(cart.hasDiscount()).toBe(true);
      expect(cart.discount()).toBe(50000);
      expect(cart.shipping()).toBe(0);
      expect(cart.total()).toBe(450000);
      expect(cart.remainingForDiscount()).toBe(0);
      expect(cart.discountProgress()).toBe(100);
    });

    it('calcula descuento redondeado y progreso limitado al 100% por encima del umbral', () => {
      cart.add(PRODUCTS[0], 'S', 'Blanco', 4); // 519.600

      expect(cart.subtotal()).toBe(519600);
      expect(cart.hasDiscount()).toBe(true);
      expect(cart.discount()).toBe(51960);
      expect(cart.shipping()).toBe(0);
      expect(cart.total()).toBe(467640);
      expect(cart.remainingForDiscount()).toBe(0);
      expect(cart.discountProgress()).toBe(100);
    });

    it('mantiene envío gratis una vez alcanzado el umbral y suma cantidades', () => {
      cart.add(PRODUCTS[3], 'M', 'Negro', 1); // 459.900
      cart.add(PRODUCTS[12], 'Única', 'Camel', 1); // 299.900

      expect(cart.count()).toBe(2);
      expect(cart.subtotal()).toBe(759800);
      expect(cart.discount()).toBe(75980);
      expect(cart.shipping()).toBe(0);
      expect(cart.total()).toBe(683820);
    });
  });

  describe('persistencia local', () => {
    it('guarda el carrito en localStorage tras cada operación', () => {
      cart.add(PRODUCTS[0], 'S', 'Blanco', 2);
      const storedAfterAdd = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '[]');
      expect(storedAfterAdd).toHaveLength(1);
      expect(storedAfterAdd[0].quantity).toBe(2);

      const key = cart.items()[0].key;
      cart.increase(key);
      expect(JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '[]')[0].quantity).toBe(3);

      cart.decrease(key);
      expect(JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '[]')[0].quantity).toBe(2);

      cart.remove(key);
      expect(JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '[]')).toEqual([]);
    });

    it('restaura un carrito válido desde localStorage', () => {
      cart.add(PRODUCTS[0], 'S', 'Blanco', 3);

      const restored = new CartService();
      expect(restored.items()).toEqual(cart.items());
      expect(restored.subtotal()).toBe(PRODUCTS[0].price * 3);
    });

    it('ignora un valor con JSON corrupto o que no sea un arreglo', () => {
      localStorage.setItem(STORAGE_KEY, '{no-es-json');
      expect(new CartService().items()).toEqual([]);

      localStorage.setItem(STORAGE_KEY, JSON.stringify({ items: [] }));
      expect(new CartService().items()).toEqual([]);

      localStorage.setItem(STORAGE_KEY, 'null');
      expect(new CartService().items()).toEqual([]);
    });

    it('filtra entradas inválidas al restaurar y conserva las válidas', () => {
      const valid = {
        key: `${PRODUCTS[0].id}__S__Blanco`,
        productId: PRODUCTS[0].id,
        name: PRODUCTS[0].name,
        category: PRODUCTS[0].category,
        price: PRODUCTS[0].price,
        image: PRODUCTS[0].images[0],
        size: 'S',
        color: 'Blanco',
        quantity: 2,
      };
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify([
          valid,
          null,
          'texto',
          [],
          { key: 'sin-precio', quantity: 1 },
          { key: 'precio-texto', price: '100', quantity: 1 },
          { key: 'precio-negativo', price: -1, quantity: 1 },
          { key: 'cantidad-cero', price: 100, quantity: 0 },
          { key: 'cantidad-negativa', price: 100, quantity: -2 },
          { key: 'cantidad-texto', price: 100, quantity: '1' },
          { ...valid, key: '' },
          { ...valid, productId: '' },
          { ...valid, name: '   ' },
          { ...valid, category: 'invalida' },
          { ...valid, price: Number.NaN },
          { ...valid, image: '' },
          { ...valid, size: '' },
          { ...valid, color: '' },
          { ...valid, quantity: 1.5 },
          { ...valid, quantity: 100 },
        ]),
      );

      const restored = new CartService();
      expect(restored.items()).toEqual([valid]);
      expect(restored.count()).toBe(2);
    });

    it('no falla si localStorage no está disponible al leer o escribir', () => {
      const getSpy = vi.spyOn(Storage.prototype, 'getItem').mockImplementation(() => {
        throw new Error('sin acceso');
      });
      const setSpy = vi.spyOn(Storage.prototype, 'setItem').mockImplementation(() => {
        throw new Error('sin acceso');
      });

      try {
        const restored = new CartService();
        expect(restored.items()).toEqual([]);
        expect(() => restored.add(PRODUCTS[0], 'S', 'Blanco')).not.toThrow();
        expect(restored.items()).toHaveLength(1);
      } finally {
        getSpy.mockRestore();
        setSpy.mockRestore();
      }
    });
  });

  describe('estado de apertura y checkout', () => {
    it('open, close y toggle controlan el drawer', () => {
      cart.open();
      expect(cart.isOpen()).toBe(true);
      cart.close();
      expect(cart.isOpen()).toBe(false);
      cart.toggle();
      expect(cart.isOpen()).toBe(true);
      cart.toggle();
      expect(cart.isOpen()).toBe(false);
    });

    it('no abre checkout si el carrito está vacío', () => {
      cart.open();
      cart.openCheckout();

      expect(cart.checkoutOpen()).toBe(false);
      expect(cart.isOpen()).toBe(true);
    });

    it('abre checkout y cierra el drawer cuando hay ítems', () => {
      cart.add(PRODUCTS[0], 'S', 'Blanco');
      cart.open();
      cart.openCheckout();

      expect(cart.checkoutOpen()).toBe(true);
      expect(cart.isOpen()).toBe(false);

      cart.closeCheckout();
      expect(cart.checkoutOpen()).toBe(false);
    });
  });
});
