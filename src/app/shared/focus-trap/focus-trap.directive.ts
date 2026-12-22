import { Directive, ElementRef, OnDestroy, effect, inject, input } from '@angular/core';
import { ScrollLockService } from '../../core/services/scroll-lock.service';

const FOCUSABLE =
  ':is(a[href],button,input,select,textarea,[tabindex]):not(:disabled):not([tabindex="-1"])';

/** Trampas activas en orden de apertura (la última está encima). */
const activeTraps: FocusTrapDirective[] = [];
/** Elementos a los que la coordinación añadió `inert`. */
const managedInert = new Set<Element>();

/** Aísla el fondo de la trampa superior; las inferiores quedan cubiertas por ella. */
function syncBackground(): void {
  const top = activeTraps[activeTraps.length - 1];
  const desired = new Set<Element>();
  if (top) {
    const doc = top.host.ownerDocument;
    let node: Element = top.host;
    while (node.parentElement && node.parentElement !== doc.body) {
      const parent = node.parentElement;
      for (const sibling of parent.children) {
        // Los toasts quedan fuera para no silenciar sus anuncios.
        if (sibling !== node && !sibling.matches('app-toast')) desired.add(sibling);
      }
      node = parent;
    }
  }

  for (const element of managedInert) {
    if (!desired.has(element)) {
      element.removeAttribute('inert');
      managedInert.delete(element);
    }
  }
  for (const element of desired) {
    if (!element.hasAttribute('inert')) {
      element.setAttribute('inert', '');
      managedInert.add(element);
    }
  }
}

/**
 * Contiene el foco dentro de un diálogo mientras está activo, vuelve al control
 * que lo abrió al cerrarse y coordina el `inert` del fondo entre diálogos
 * solapados. También bloquea el scroll del documento mientras está activo.
 */
@Directive({
  selector: '[appFocusTrap]',
})
export class FocusTrapDirective implements OnDestroy {
  readonly appFocusTrap = input(false);
  readonly host: HTMLElement;

  private readonly lock = inject(ScrollLockService);
  private on = false;
  private prev: HTMLElement | null = null;
  private returnTo: HTMLElement | null = null;
  private added = false;

  private readonly keydown = (event: KeyboardEvent): void => {
    if (activeTraps[activeTraps.length - 1] !== this || event.key !== 'Tab') return;
    const host = this.host;
    const items = this.items();
    if (!items.length) {
      event.preventDefault();
      host.focus();
      return;
    }
    const first = items[0];
    const last = items[items.length - 1];
    const current = host.ownerDocument.activeElement;
    const outside = !current || !host.contains(current);
    const atEdge = event.shiftKey ? current === first || outside : current === last || outside;
    if (atEdge) {
      event.preventDefault();
      (event.shiftKey ? last : first).focus();
    }
  };

  constructor(elementRef: ElementRef<HTMLElement>) {
    this.host = elementRef.nativeElement;
    effect(() => {
      if (this.appFocusTrap()) this.start();
      else this.stop();
    });
  }

  ngOnDestroy(): void {
    this.stop();
  }

  private start(): void {
    if (this.on) return;
    const host = this.host;
    const doc = host.ownerDocument;
    this.on = true;
    this.lock.lock(this);

    const current = doc.activeElement;
    const other = activeTraps[activeTraps.length - 1];
    this.returnTo =
      current instanceof HTMLElement && other?.host.contains(current) ? current : null;
    const inTrap = activeTraps.some((trap) => !!current && trap.host.contains(current));
    if (other && (inTrap || !current || current === doc.body)) {
      // La capa nueva hereda el foco original para no apuntar a controles de
      // la capa que se está cerrando.
      this.prev = other.prev?.isConnected ? other.prev : null;
    } else {
      this.prev =
        current instanceof HTMLElement && current !== doc.body && !host.contains(current)
          ? current
          : null;
    }

    activeTraps.push(this);
    syncBackground();
    doc.addEventListener('keydown', this.keydown, true);

    if (!host.hasAttribute('tabindex')) {
      host.setAttribute('tabindex', '-1');
      this.added = true;
    }
    this.focus();
  }

  private stop(): void {
    if (!this.on) return;
    const host = this.host;
    const doc = host.ownerDocument;
    this.on = false;
    this.lock.unlock(this);
    doc.removeEventListener('keydown', this.keydown, true);

    if (this.added) {
      host.removeAttribute('tabindex');
      this.added = false;
    }

    const index = activeTraps.indexOf(this);
    if (index >= 0) activeTraps.splice(index, 1);
    if (index === activeTraps.length) syncBackground();

    const backTo = this.returnTo;
    this.returnTo = null;
    const current = doc.activeElement;
    const remaining = activeTraps[activeTraps.length - 1];
    if (remaining) {
      if (!remaining.prev && this.prev?.isConnected) {
        remaining.prev = this.prev;
      }
      if (backTo && remaining.host.contains(backTo)) {
        backTo.focus();
      } else if (!current || current === doc.body || !remaining.host.contains(current)) {
        remaining.focus();
      }
      return;
    }

    const target = this.prev;
    this.prev = null;
    if (target?.isConnected && (!current || current === doc.body || host.contains(current))) {
      target.focus();
    }
  }

  private items(): HTMLElement[] {
    return [...this.host.querySelectorAll<HTMLElement>(FOCUSABLE)].filter((element) => {
      if (element.closest('[inert],[hidden],[aria-hidden=true]')) return false;
      const style = getComputedStyle(element);
      return style.display !== 'none' && style.visibility !== 'hidden';
    });
  }

  private focus(): void {
    (this.items()[0] ?? this.host).focus();
  }
}
