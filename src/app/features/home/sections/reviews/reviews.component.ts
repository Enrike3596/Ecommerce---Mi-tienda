import {
  AfterViewInit,
  Component,
  ElementRef,
  HostListener,
  ViewChild,
  computed,
  inject,
  signal,
} from '@angular/core';
import { REVIEWS } from '../../../../core/data/products.data';
import { ToastService } from '../../../../core/services/toast.service';
import { RatingStarsComponent } from '../../../../shared/rating-stars/rating-stars.component';

@Component({
  selector: 'app-reviews',
  imports: [RatingStarsComponent],
  templateUrl: './reviews.component.html',
})
export class ReviewsComponent implements AfterViewInit {
  private readonly toast = inject(ToastService);

  protected readonly reviews = REVIEWS;
  protected readonly active = signal(0);
  protected readonly pageCount = signal(REVIEWS.length);
  protected readonly atStart = signal(true);
  protected readonly atEnd = signal(false);
  protected readonly pages = computed(() =>
    Array.from({ length: this.pageCount() }, (_, index) => index),
  );

  @ViewChild('track') private track?: ElementRef<HTMLDivElement>;

  ngAfterViewInit(): void {
    setTimeout(() => this.updateScrollState());
  }

  @HostListener('window:resize')
  protected onResize(): void {
    this.updateScrollState();
  }

  protected scroll(direction: -1 | 1): void {
    const track = this.track?.nativeElement;
    if (!track) return;

    track.scrollBy({ left: direction * this.step(), behavior: 'smooth' });
  }

  protected goTo(index: number): void {
    const track = this.track?.nativeElement;
    if (!track) return;

    const card = track.querySelectorAll<HTMLElement>('[data-review]')[index];
    if (!card) return;

    track.scrollTo({ left: card.offsetLeft - track.offsetLeft, behavior: 'smooth' });
  }

  protected onScroll(): void {
    this.updateScrollState();
  }

  private step(): number {
    const track = this.track?.nativeElement;
    if (!track) return 0;

    const card = track.querySelector<HTMLElement>('[data-review]');
    if (!card) return track.clientWidth;

    const gap = Number.parseFloat(getComputedStyle(track).columnGap || '0') || 0;
    return card.offsetWidth + gap;
  }

  private updateScrollState(): void {
    const track = this.track?.nativeElement;
    if (!track) return;

    const step = this.step();
    if (step <= 0) return;

    const visible = Math.max(1, Math.round(track.clientWidth / step));
    const pages = Math.max(1, this.reviews.length - visible + 1);
    const maxScroll = track.scrollWidth - track.clientWidth;

    this.pageCount.set(pages);
    this.active.set(Math.min(pages - 1, Math.round(track.scrollLeft / step)));
    this.atStart.set(track.scrollLeft <= 4);
    this.atEnd.set(track.scrollLeft >= maxScroll - 4);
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
