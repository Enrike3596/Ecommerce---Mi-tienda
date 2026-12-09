import { Component, computed, inject, signal } from '@angular/core';
import { REVIEWS } from '../../../../core/data/products.data';
import { ToastService } from '../../../../core/services/toast.service';
import { RatingStarsComponent } from '../../../../shared/rating-stars/rating-stars.component';

@Component({
  selector: 'app-reviews',
  imports: [RatingStarsComponent],
  templateUrl: './reviews.component.html',
})
export class ReviewsComponent {
  private readonly toast = inject(ToastService);

  protected readonly reviews = REVIEWS;
  protected readonly showAll = signal(false);
  protected readonly visibleReviews = computed(() =>
    this.showAll() ? this.reviews : this.reviews.slice(0, 3),
  );

  protected readonly distribution = [
    { stars: 5, percent: 86 },
    { stars: 4, percent: 10 },
    { stars: 3, percent: 3 },
    { stars: 2, percent: 1 },
    { stars: 1, percent: 0 },
  ];

  protected toggleAll(): void {
    this.showAll.update((value) => !value);
  }

  protected writeReview(): void {
    this.toast.show(
      'Comparte tu experiencia',
      'info',
      'Escríbenos desde el formulario de contacto y publicaremos tu opinión.',
    );
    document.getElementById('contacto')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}
