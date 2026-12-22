import { Component, ElementRef, computed, HostListener, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CategoryFilter, Product } from '../../core/models/product.model';
import { CartService } from '../../core/services/cart.service';
import { ProductService } from '../../core/services/product.service';
import { ShopStore } from '../../core/services/shop.store';
import { ThemeService } from '../../core/services/theme.service';
import { formatPrice } from '../../core/utils/format';
import { AuthModalComponent } from '../auth-modal/auth-modal.component';
import { FocusTrapDirective } from '../focus-trap/focus-trap.directive';

@Component({
  selector: 'app-header',
  imports: [FormsModule, AuthModalComponent, FocusTrapDirective],
  templateUrl: './header.component.html',
})
export class HeaderComponent {
  protected readonly cart = inject(CartService);
  protected readonly theme = inject(ThemeService);
  protected readonly shop = inject(ShopStore);
  protected readonly products = inject(ProductService);

  protected readonly searchOpen = signal(false);
  protected readonly mobileOpen = signal(false);
  protected readonly collectionsOpen = signal(false);
  protected readonly authOpen = signal(false);
  protected readonly searchTerm = signal('');
  protected readonly formatPrice = formatPrice;

  protected readonly results = computed(() => this.products.search(this.searchTerm(), 5));
  private readonly collectionsButton =
    viewChild<ElementRef<HTMLButtonElement>>('collectionsButton');

  protected readonly announcements = [
    'Envío gratis en pedidos superiores a $500.000',
    'Nueva colección SS26 · series limitadas',
    'Devoluciones sin costo durante 30 días',
    'Pago seguro · cuotas sin interés',
  ];

  protected readonly primaryLinks = [
    { label: 'Inicio', href: '#inicio' },
    { label: 'Tienda', href: '#tienda' },
  ];

  protected readonly secondaryLinks = [
    { label: 'Nosotros', href: '#nosotros' },
    { label: 'Opiniones', href: '#opiniones' },
    { label: 'Contacto', href: '#contacto' },
  ];

  protected readonly allLinks = [...this.primaryLinks, ...this.secondaryLinks];

  protected readonly popularSearches = ['Lino', 'Denim', 'Abrigos', 'Sneakers'];

  @HostListener('document:keydown.escape')
  protected onEscape(): void {
    if (this.authOpen()) {
      this.closeAuth();
    } else if (this.searchOpen()) {
      this.closeSearch();
    } else if (this.mobileOpen()) {
      this.mobileOpen.set(false);
    } else if (this.collectionsOpen()) {
      this.collectionsOpen.set(false);
      this.collectionsButton()?.nativeElement.focus();
    }
  }

  @HostListener('document:click', ['$event'])
  protected onDocumentClick(event: MouseEvent): void {
    if (!this.collectionsOpen()) return;
    const target = event.target;
    if (target instanceof Element && target.closest('[data-collections]')) return;
    this.collectionsOpen.set(false);
  }

  protected toggleSearch(): void {
    this.searchOpen.update((open) => !open);
    this.mobileOpen.set(false);
    this.collectionsOpen.set(false);
  }

  protected closeSearch(): void {
    this.searchOpen.set(false);
    this.searchTerm.set('');
  }

  protected toggleCollections(): void {
    this.collectionsOpen.update((open) => !open);
    this.mobileOpen.set(false);
    this.searchOpen.set(false);
  }

  protected onSearchInput(value: string): void {
    this.searchTerm.set(value);
  }

  protected submitSearch(): void {
    this.shop.query.set(this.searchTerm().trim());
    this.closeSearch();
    this.scrollToCatalog();
  }

  protected useTerm(term: string): void {
    this.shop.query.set(term);
    this.closeSearch();
    this.scrollToCatalog();
  }

  protected openProduct(product: Product): void {
    this.shop.openQuickView(product);
    this.closeSearch();
  }

  protected selectCategory(category: CategoryFilter): void {
    this.shop.setCategory(category);
    this.mobileOpen.set(false);
    this.collectionsOpen.set(false);
    this.scrollToCatalog();
  }

  protected countFor(category: CategoryFilter): number {
    return category === 'todos'
      ? this.products.all.length
      : this.products.all.filter((product) => product.category === category).length;
  }

  protected toggleMobile(): void {
    this.mobileOpen.update((open) => !open);
    this.searchOpen.set(false);
    this.collectionsOpen.set(false);
  }

  protected openAuth(): void {
    this.authOpen.set(true);
    this.mobileOpen.set(false);
  }

  protected closeAuth(): void {
    this.authOpen.set(false);
  }

  protected scrollToCatalog(): void {
    document.getElementById('tienda')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}
