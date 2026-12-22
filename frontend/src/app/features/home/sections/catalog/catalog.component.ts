import { Component, computed, inject, signal } from '@angular/core';
import { CategoryFilter, SortOption } from '../../../../core/models/product.model';
import { ProductService } from '../../../../core/services/product.service';
import { MAX_PRICE, ShopStore } from '../../../../core/services/shop.store';
import { formatPrice } from '../../../../core/utils/format';
import { ProductCardComponent } from '../../../../shared/product-card/product-card.component';

@Component({
  selector: 'app-catalog',
  imports: [ProductCardComponent],
  templateUrl: './catalog.component.html',
})
export class CatalogComponent {
  private readonly products = inject(ProductService);
  protected readonly shop = inject(ShopStore);

  protected readonly categories = this.products.categories;
  protected readonly filtersOpen = signal(false);
  protected readonly onlyNew = signal(false);
  protected readonly formatPrice = formatPrice;
  protected readonly maxPriceLimit = MAX_PRICE;
  protected readonly minPriceLimit = 50000;

  protected readonly sizes = [
    'Todas',
    'XS',
    'S',
    'M',
    'L',
    'XL',
    '28',
    '30',
    '32',
    '34',
    '36',
    '38',
    '39',
    '40',
    '41',
    '42',
    '43',
    'Única',
  ];

  protected readonly sortOptions: { value: SortOption; label: string }[] = [
    { value: 'destacados', label: 'Destacados' },
    { value: 'precio-asc', label: 'Precio: menor a mayor' },
    { value: 'precio-desc', label: 'Precio: mayor a menor' },
    { value: 'rating', label: 'Mejor valorados' },
    { value: 'nuevos', label: 'Novedades' },
  ];

  protected readonly activeFilterCount = computed(() => {
    let count = 0;
    if (this.shop.category() !== 'todos') count++;
    if (this.shop.size() !== 'todas') count++;
    if (this.shop.maxPrice() !== MAX_PRICE) count++;
    if (this.onlyNew()) count++;
    return count;
  });

  protected readonly filtered = computed(() => {
    const query = this.shop.query().trim().toLowerCase();
    const category = this.shop.category();
    const size = this.shop.size();
    const maxPrice = this.shop.maxPrice();
    const onlyNew = this.onlyNew();

    const list = this.products.all.filter((product) => {
      const haystack =
        `${product.name} ${product.description} ${product.category} ${product.material}`.toLowerCase();
      const matchesQuery = !query || haystack.includes(query);
      const matchesCategory = category === 'todos' || product.category === category;
      const matchesSize = size === 'todas' || product.sizes.includes(size);
      const matchesPrice = product.price <= maxPrice;
      const matchesNew = !onlyNew || product.isNew === true;
      return matchesQuery && matchesCategory && matchesSize && matchesPrice && matchesNew;
    });

    switch (this.shop.sort()) {
      case 'precio-asc':
        return [...list].sort((a, b) => a.price - b.price);
      case 'precio-desc':
        return [...list].sort((a, b) => b.price - a.price);
      case 'rating':
        return [...list].sort((a, b) => b.rating - a.rating || b.reviews - a.reviews);
      case 'nuevos':
        return [...list].sort(
          (a, b) => Number(b.isNew ?? false) - Number(a.isNew ?? false) || b.reviews - a.reviews,
        );
      default:
        return [...list].sort(
          (a, b) => Number(b.featured ?? false) - Number(a.featured ?? false),
        );
    }
  });

  protected onSearch(event: Event): void {
    this.shop.query.set((event.target as HTMLInputElement).value);
  }

  protected onSort(event: Event): void {
    this.shop.sort.set((event.target as HTMLSelectElement).value as SortOption);
  }

  protected onSize(event: Event): void {
    this.shop.size.set((event.target as HTMLSelectElement).value);
  }

  protected onPrice(event: Event): void {
    this.shop.maxPrice.set(Number((event.target as HTMLInputElement).value));
  }

  protected clearFilters(): void {
    this.shop.resetFilters();
    this.onlyNew.set(false);
  }

  protected categoryClass(category: CategoryFilter): string {
    const base =
      'inline-flex shrink-0 items-center justify-center rounded-full border px-4 py-2 text-xs font-bold transition-all duration-300 ';
    return (
      base +
      (this.shop.category() === category
        ? 'border-ink-500 bg-ink-500 text-white shadow-md shadow-ink-500/15 dark:border-white dark:bg-white dark:text-ink-500'
        : 'border-ink-500/10 bg-white text-ink-500/60 hover:border-ocean-500/40 hover:text-ocean-600 dark:border-white/10 dark:bg-white/5 dark:text-alice-700/60 dark:hover:border-horizon-500/40 dark:hover:text-horizon-400')
    );
  }
}
