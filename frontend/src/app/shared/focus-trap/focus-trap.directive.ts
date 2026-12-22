import { Directive, ElementRef, AfterViewInit, OnDestroy, inject, Input } from '@angular/core';

/**
 * Directiva que atrapa el foco de teclado dentro del elemento host.
 * Útil para modales, paneles y overlays de accesibilidad.
 *
 * Uso:
 *   <div appFocusTrap>...</div>
 *   <div [appFocusTrap]="isOpen">...</div>
 */
@Directive({
  selector: '[appFocusTrap]',
  standalone: true,
})
export class FocusTrapDirective implements AfterViewInit, OnDestroy {
  private readonly el = inject<ElementRef<HTMLElement>>(ElementRef);
  private keydownListener: ((event: KeyboardEvent) => void) | null = null;

  @Input() appFocusTrap = true;

  ngAfterViewInit(): void {
    if (this.appFocusTrap) {
      this.trapFocus();
    }
  }

  ngOnDestroy(): void {
    this.removeListener();
  }

  private trapFocus(): void {
    const host = this.el.nativeElement;
    if (!host) return;

    // Seleccionar todos los elementos enfocables dentro del host
    const focusableElements = host.querySelectorAll<HTMLElement>(
      'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
    );

    if (focusableElements.length === 0) {
      // Si no hay elementos enfocables internos, hacer enfocable al propio host
      host.setAttribute('tabindex', '-1');
      host.focus();
      return;
    }

    const first = focusableElements[0];
    const last = focusableElements[focusableElements.length - 1];

    this.keydownListener = (event: KeyboardEvent) => {
      if (event.key !== 'Tab') return;

      if (event.shiftKey) {
        // Shift + Tab: ir al último elemento si estamos en el primero
        if (document.activeElement === first || document.activeElement === host) {
          event.preventDefault();
          last.focus();
        }
      } else {
        // Tab: volver al primero si estamos en el último
        if (document.activeElement === last) {
          event.preventDefault();
          first.focus();
        }
      }
    };

    host.addEventListener('keydown', this.keydownListener);

    // Enfocar el primer elemento al activar la trampa
    first.focus();
  }

  private removeListener(): void {
    if (this.keydownListener) {
      const host = this.el.nativeElement;
      host.removeEventListener('keydown', this.keydownListener);
      this.keydownListener = null;
    }
  }
}
