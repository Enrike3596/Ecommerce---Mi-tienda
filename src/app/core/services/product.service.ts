import { Injectable } from '@angular/core';
import { CATEGORIES, PRODUCTS } from '../data/products.data';
import { CategoryId, Product } from '../models/product.model';

@Injectable({ providedIn: 'root' })
export class ProductService {
  readonly all = PRODUCTS;
  readonly categories = CATEGORIES;

  byId(id: string): Product | undefined {
    return this.all.find((product) => product.id === id);
  }

  categoryLabel(id: CategoryId): string {
    return this.categories.find((category) => category.id === id)?.label ?? id;
  }

  search(term: string, limit = 5): Product[] {
    const query = term.trim().toLowerCase();
    if (query.length < 2) return [];

    return this.all
      .filter((product) =>
        `${product.name} ${product.description} ${product.category} ${product.material}`
          .toLowerCase()
          .includes(query),
      )
      .slice(0, limit);
  }
}
