export type CategoryId = 'mujer' | 'hombre' | 'abrigos' | 'calzado' | 'accesorios';

export type CategoryFilter = CategoryId | 'todos';

export interface ProductColor {
  name: string;
  hex: string;
}

export interface Product {
  id: string;
  name: string;
  category: CategoryId;
  price: number;
  compareAt?: number;
  description: string;
  material: string;
  details: string[];
  images: string[];
  colors: ProductColor[];
  sizes: string[];
  rating: number;
  reviews: number;
  badge?: string;
  isNew?: boolean;
  featured?: boolean;
}

export interface Category {
  id: CategoryFilter;
  label: string;
}

export type SortOption = 'destacados' | 'precio-asc' | 'precio-desc' | 'rating' | 'nuevos';

export interface CartItem {
  key: string;
  productId: string;
  name: string;
  category: CategoryId;
  price: number;
  image: string;
  size: string;
  color: string;
  quantity: number;
}

export interface Review {
  id: number;
  name: string;
  location: string;
  rating: number;
  text: string;
  product: string;
  initials: string;
  accent: string;
  verified: boolean;
}
