import { Component, inject } from '@angular/core';
import { ToastService } from '../../core/services/toast.service';

@Component({
  selector: 'app-toast',
  template: `
    <div
      class="pointer-events-none fixed inset-x-4 top-32 z-[130] flex flex-col gap-3 sm:inset-x-auto sm:right-6 sm:top-28 sm:w-full sm:max-w-sm"
      aria-live="polite"
      aria-atomic="false"
    >
      @for (toast of toasts.toasts(); track toast.id) {
        <div
          class="pointer-events-auto flex animate-toast-in items-start gap-3 rounded-2xl border border-ink-500/10 bg-white p-4 shadow-2xl dark:border-white/10 dark:bg-ink-400"
          role="status"
        >
          <span
            [class]="
              'mt-0.5 flex h-8 w-8 shrink-0 items-center justify-center rounded-full ' +
              (toast.type === 'success'
                ? 'bg-emerald-500/10 text-emerald-500'
                : toast.type === 'error'
                  ? 'bg-rose-500/10 text-rose-500'
                  : 'bg-ocean-500/10 text-ocean-600 dark:text-horizon-400')
            "
          >
            @if (toast.type === 'success') {
              <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
                <path stroke-linecap="round" stroke-linejoin="round" d="m5 13 4 4L19 7" />
              </svg>
            } @else if (toast.type === 'error') {
              <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v4m0 4h.01M10.3 3.9 1.8 18a2 2 0 0 0 1.7 3h17a2 2 0 0 0 1.7-3L13.7 3.9a2 2 0 0 0-3.4 0Z" />
              </svg>
            } @else {
              <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M12 16v-4m0-4h.01M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0Z" />
              </svg>
            }
          </span>

          <div class="min-w-0 flex-1">
            <p class="text-sm font-bold text-ink-500 dark:text-white">{{ toast.message }}</p>
            @if (toast.detail) {
              <p class="mt-0.5 text-xs text-ink-500/55 dark:text-alice-700/50">{{ toast.detail }}</p>
            }
          </div>

          <button
            type="button"
            class="icon-btn -mr-2 -mt-2 h-8 w-8"
            aria-label="Cerrar notificación"
            (click)="toasts.dismiss(toast.id)"
          >
            <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" d="M6 6l12 12M18 6 6 18" />
            </svg>
          </button>
        </div>
      }
    </div>
  `,
})
export class ToastComponent {
  protected readonly toasts = inject(ToastService);
}
