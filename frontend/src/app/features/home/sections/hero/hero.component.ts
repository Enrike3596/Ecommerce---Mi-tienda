import { Component, OnDestroy, inject, signal } from '@angular/core';
import { HERO_SLIDES } from '../../../../core/data/products.data';
import { CategoryFilter } from '../../../../core/models/product.model';
import { ShopStore } from '../../../../core/services/shop.store';

@Component({
  selector: 'app-hero',
  templateUrl: './hero.component.html',
})
export class HeroComponent implements OnDestroy {
  private readonly shop = inject(ShopStore);

  protected readonly slides = HERO_SLIDES;
  protected readonly index = signal(0);
  protected readonly paused = signal(false);

  private readonly timer = setInterval(() => {
    if (!this.paused()) this.next();
  }, 6500);

  ngOnDestroy(): void {
    clearInterval(this.timer);
  }

  protected next(): void {
    this.index.update((index) => (index + 1) % this.slides.length);
  }

  protected prev(): void {
    this.index.update((index) => (index - 1 + this.slides.length) % this.slides.length);
  }

  protected goTo(index: number): void {
    this.index.set(index);
  }

  protected selectCategory(category: CategoryFilter): void {
    this.shop.setCategory(category);
  }

  protected pause(): void {
    this.paused.set(true);
  }

  protected resume(): void {
    this.paused.set(false);
  }
}
