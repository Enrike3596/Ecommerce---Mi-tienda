import { CUSTOM_ELEMENTS_SCHEMA, Component, signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FocusTrapDirective } from './focus-trap.directive';

@Component({
  imports: [FocusTrapDirective],
  template: `
    <button id="outside" type="button">Fuera</button>
    <button id="open" type="button" (click)="open.set(true)">Abrir</button>
    <div id="trap" role="dialog" aria-modal="true" [appFocusTrap]="open()">
      <button id="cssHidden" type="button" style="display: none">Oculto CSS</button>
      <button id="hiddenAttr" type="button" hidden>Oculto atributo</button>
      <div aria-hidden="true"><button id="ariaHidden" type="button">Oculto aria</button></div>
      <button id="first" type="button">Primero</button>
      <button id="second" type="button">Segundo</button>
    </div>
    <button id="other" type="button">Otro</button>
  `,
})
class TestHostComponent {
  readonly open = signal(false);
}

@Component({
  imports: [FocusTrapDirective],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
  template: `
    <button id="opener" type="button" (click)="quickView.set(true)">Abrir vista rápida</button>
    <div id="drawer" role="dialog" aria-modal="true" [appFocusTrap]="cartOpen()">
      <button id="drawerFirst" type="button" (click)="cartOpen.set(false)">Seguir</button>
      <button id="drawerSecond" type="button">Otro control</button>
    </div>
    @if (quickView()) {
      <div id="quick" role="dialog" aria-modal="true" [appFocusTrap]="true">
        <button id="add" type="button" (click)="goToCart()">Añadir al carrito</button>
        <button id="quickSecond" type="button">Ver detalles</button>
      </div>
    }
    <button id="other" type="button">Otro</button>
    <app-toast>Toast</app-toast>
  `,
})
class OverlapHostComponent {
  readonly quickView = signal(false);
  readonly cartOpen = signal(false);

  goToCart(): void {
    this.quickView.set(false);
    this.cartOpen.set(true);
  }
}

describe('FocusTrapDirective', () => {
  let fixture: ComponentFixture<TestHostComponent>;
  let host: TestHostComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TestHostComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(TestHostComponent);
    host = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    fixture.destroy();
  });

  const root = () => fixture.nativeElement as HTMLElement;
  const element = (id: string) => root().querySelector<HTMLElement>(`#${id}`)!;

  async function setOpen(open: boolean): Promise<void> {
    host.open.set(open);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  it('enfoca el primer control, marca el fondo como inert y restaura el foco al cerrar', async () => {
    const outside = element('outside');
    outside.focus();
    expect(document.activeElement).toBe(outside);

    await setOpen(true);

    expect(document.activeElement).toBe(element('first'));
    expect(element('trap').hasAttribute('inert')).toBe(false);
    expect(element('outside').hasAttribute('inert')).toBe(true);
    expect(element('open').hasAttribute('inert')).toBe(true);
    expect(element('other').hasAttribute('inert')).toBe(true);

    await setOpen(false);

    expect(element('outside').hasAttribute('inert')).toBe(false);
    expect(element('open').hasAttribute('inert')).toBe(false);
    expect(element('other').hasAttribute('inert')).toBe(false);
    expect(document.activeElement).toBe(outside);
  });

  it('omite controles ocultos por CSS, atributo o aria-hidden al elegir el foco inicial', async () => {
    await setOpen(true);

    expect(document.activeElement).toBe(element('first'));
    expect(element('cssHidden')).not.toBe(document.activeElement);
    expect(element('hiddenAttr')).not.toBe(document.activeElement);
    expect(element('ariaHidden')).not.toBe(document.activeElement);
  });

  it('cicla el foco con Tab y Shift+Tab dentro del diálogo', async () => {
    await setOpen(true);

    const first = element('first');
    const second = element('second');

    second.focus();
    second.dispatchEvent(
      new KeyboardEvent('keydown', { key: 'Tab', bubbles: true, cancelable: true }),
    );
    expect(document.activeElement).toBe(first);

    first.dispatchEvent(
      new KeyboardEvent('keydown', {
        key: 'Tab',
        shiftKey: true,
        bubbles: true,
        cancelable: true,
      }),
    );
    expect(document.activeElement).toBe(second);
  });
});

describe('FocusTrapDirective (trampas solapadas)', () => {
  let fixture: ComponentFixture<OverlapHostComponent>;
  let host: OverlapHostComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OverlapHostComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(OverlapHostComponent);
    host = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    fixture.destroy();
  });

  const root = () => fixture.nativeElement as HTMLElement;
  const element = (id: string) => root().querySelector<HTMLElement>(`#${id}`)!;

  async function settle(): Promise<void> {
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  it('mantiene el fondo inerte y transfiere el foco al cerrar la vista rápida y abrir el carrito en el mismo ciclo', async () => {
    const opener = element('opener');
    const toast = root().querySelector('app-toast')!;
    opener.focus();
    expect(document.activeElement).toBe(opener);

    host.quickView.set(true);
    await settle();
    expect(document.activeElement).toBe(element('add'));
    expect(element('other').hasAttribute('inert')).toBe(true);
    expect(element('drawer').hasAttribute('inert')).toBe(true);

    // Mismo tick: se destruye la vista rápida y se abre el carrito.
    element('add').click();
    await settle();

    expect(root().querySelector('#quick')).toBeNull();
    expect(element('drawer').hasAttribute('inert')).toBe(false);
    expect(element('drawerFirst')).toBe(document.activeElement);
    expect(element('opener').hasAttribute('inert')).toBe(true);
    expect(element('other').hasAttribute('inert')).toBe(true);
    expect(toast.hasAttribute('inert')).toBe(false);

    element('drawerFirst').click();
    await settle();

    expect(element('opener').hasAttribute('inert')).toBe(false);
    expect(element('other').hasAttribute('inert')).toBe(false);
    expect(toast.hasAttribute('inert')).toBe(false);
    expect(document.activeElement).toBe(opener);
  });

  it('al cerrar la capa superior devuelve el foco a la inferior y conserva su foco previo', async () => {
    const opener = element('opener');
    opener.focus();

    host.quickView.set(true);
    await settle();
    expect(document.activeElement).toBe(element('add'));
    element('quickSecond').focus();

    host.cartOpen.set(true);
    await settle();
    expect(document.activeElement).toBe(element('drawerFirst'));
    expect(element('quick').hasAttribute('inert')).toBe(true);
    expect(element('drawer').hasAttribute('inert')).toBe(false);

    host.cartOpen.set(false);
    await settle();
    expect(element('quick').hasAttribute('inert')).toBe(false);
    expect(element('other').hasAttribute('inert')).toBe(true);
    expect(document.activeElement).toBe(element('quickSecond'));

    host.quickView.set(false);
    await settle();
    expect(element('other').hasAttribute('inert')).toBe(false);
    expect(document.activeElement).toBe(opener);
  });

  it('solo la trampa superior gestiona Tab y Shift+Tab cuando hay dos capas activas', async () => {
    host.quickView.set(true);
    await settle();
    host.cartOpen.set(true);
    await settle();

    const first = element('drawerFirst');
    const second = element('drawerSecond');
    expect(document.activeElement).toBe(first);

    const forward = new KeyboardEvent('keydown', {
      key: 'Tab',
      bubbles: true,
      cancelable: true,
    });
    first.dispatchEvent(forward);
    expect(forward.defaultPrevented).toBe(false);
    expect(document.activeElement).toBe(first);

    second.focus();
    const wrap = new KeyboardEvent('keydown', {
      key: 'Tab',
      bubbles: true,
      cancelable: true,
    });
    second.dispatchEvent(wrap);
    expect(wrap.defaultPrevented).toBe(true);
    expect(document.activeElement).toBe(first);

    const back = new KeyboardEvent('keydown', {
      key: 'Tab',
      shiftKey: true,
      bubbles: true,
      cancelable: true,
    });
    first.dispatchEvent(back);
    expect(back.defaultPrevented).toBe(true);
    expect(document.activeElement).toBe(second);
  });
});
