import { Component, computed, input } from '@angular/core';

@Component({
  selector: 'app-rating-stars',
  template: `
    <div
      class="flex items-center gap-0.5"
      [attr.aria-label]="'Valoración de ' + value() + ' sobre 5'"
      role="img"
    >
      @for (star of stars; track star) {
        <svg
          [class]="
            (size() === 'md' ? 'h-4 w-4 ' : 'h-3.5 w-3.5 ') +
            (star <= rounded() ? 'text-amber-400' : 'text-ink-500/15 dark:text-white/15')
          "
          viewBox="0 0 20 20"
          fill="currentColor"
          aria-hidden="true"
        >
          <path
            d="M9.05 2.93c.3-.92 1.6-.92 1.9 0l1.57 4.84h5.09c.97 0 1.37 1.24.59 1.81l-4.12 2.99 1.57 4.84c.3.92-.75 1.69-1.54 1.12l-4.12-3-4.12 3c-.79.57-1.84-.2-1.54-1.12l1.57-4.84-4.12-3c-.78-.57-.38-1.8.59-1.8h5.09L9.05 2.93Z"
          />
        </svg>
      }
      @if (showValue()) {
        <span class="ml-1 text-xs font-bold text-ink-500/60 dark:text-alice-700/55">
          {{ value().toFixed(1) }}
        </span>
      }
    </div>
  `,
})
export class RatingStarsComponent {
  readonly value = input(0);
  readonly showValue = input(false);
  readonly size = input<'sm' | 'md'>('sm');

  protected readonly stars = [1, 2, 3, 4, 5];
  protected readonly rounded = computed(() => Math.round(this.value()));
}
