import { computed, Injectable, signal } from '@angular/core';
import { CategoryFilter, Product, SortOption } from '../models/product.model';

export const MIN_PRICE = 50000;
export const MAX_PRICE = 600000;

@Injectable({ providedIn: 'root' })
export class ShopStore {
  readonly query = signal('');
  readonly category = signal<CategoryFilter>('todos');
  readonly size = signal('todas');
  readonly maxPrice = signal(MAX_PRICE);
  readonly sort = signal<SortOption>('destacados');
  readonly onlyNew = signal(false);
  readonly selectedProduct = signal<Product | null>(null);

  readonly hasActiveFilters = computed(
    () =>
      this.query().trim().length > 0 ||
      this.category() !== 'todos' ||
      this.size() !== 'todas' ||
      this.maxPrice() !== MAX_PRICE ||
      this.sort() !== 'destacados' ||
      this.onlyNew(),
  );

  setCategory(category: CategoryFilter): void {
    this.category.set(category);
  }

  openQuickView(product: Product): void {
    this.selectedProduct.set(product);
  }

  closeQuickView(): void {
    this.selectedProduct.set(null);
  }

  resetFilters(): void {
    this.query.set('');
    this.category.set('todos');
    this.size.set('todas');
    this.maxPrice.set(MAX_PRICE);
    this.sort.set('destacados');
    this.onlyNew.set(false);
  }

  goToCatalog(category?: CategoryFilter): void {
    if (category) this.category.set(category);
    if (typeof document !== 'undefined') {
      document.getElementById('tienda')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }

  goToNewArrivals(): void {
    this.resetFilters();
    this.onlyNew.set(true);
    this.goToCatalog();
  }
}
