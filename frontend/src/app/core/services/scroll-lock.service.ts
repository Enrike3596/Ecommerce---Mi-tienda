import { Injectable } from '@angular/core';

/**
 * Bloqueo compartido del scroll del documento.
 * Varios componentes pueden mantener el bloqueo a la vez sin pisarse entre sí.
 */
@Injectable({ providedIn: 'root' })
export class ScrollLockService {
  private readonly locks = new Set<unknown>();
  private previousOverflow: string | null = null;

  lock(owner: unknown): void {
    this.locks.add(owner);
    this.apply();
  }

  unlock(owner: unknown): void {
    if (!this.locks.delete(owner)) return;
    this.apply();
  }

  set(owner: unknown, active: boolean): void {
    if (active) this.lock(owner);
    else this.unlock(owner);
  }

  isLocked(): boolean {
    return this.locks.size > 0;
  }

  private apply(): void {
    if (this.locks.size > 0) {
      this.previousOverflow ??= document.body.style.overflow;
      document.body.style.overflow = 'hidden';
    } else if (this.previousOverflow !== null) {
      document.body.style.overflow = this.previousOverflow;
      this.previousOverflow = null;
    }
  }
}
