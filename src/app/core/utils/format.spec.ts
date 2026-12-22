import { discountPercent, formatPrice } from './format';

describe('format utils', () => {
  describe('formatPrice', () => {
    it('formatea precios en pesos colombianos con separador de miles', () => {
      expect(formatPrice(129900)).toBe('$ 129.900');
      expect(formatPrice(500000)).toBe('$ 500.000');
      expect(formatPrice(1234567)).toBe('$ 1.234.567');
    });

    it('formatea cero y valores negativos', () => {
      expect(formatPrice(0)).toBe('$ 0');
      expect(formatPrice(-1000)).toBe('-$ 1.000');
    });

    it('no deja espacios no separables en el resultado', () => {
      expect(formatPrice(159900)).not.toContain('\u00a0');
    });
  });

  describe('discountPercent', () => {
    it('calcula y redondea el porcentaje de descuento', () => {
      expect(discountPercent(129900, 159900)).toBe(19);
      expect(discountPercent(289900, 339900)).toBe(15);
      expect(discountPercent(349900, 399900)).toBe(13);
    });

    it('devuelve null si no hay precio de comparación o no hay descuento real', () => {
      expect(discountPercent(129900)).toBeNull();
      expect(discountPercent(129900, undefined)).toBeNull();
      expect(discountPercent(129900, 0)).toBeNull();
      expect(discountPercent(129900, 129900)).toBeNull();
      expect(discountPercent(129900, 100000)).toBeNull();
    });
  });
});
