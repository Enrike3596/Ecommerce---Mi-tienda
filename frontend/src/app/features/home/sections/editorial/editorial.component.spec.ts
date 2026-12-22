import { ComponentFixture, TestBed } from '@angular/core/testing';
import { EditorialComponent } from './editorial.component';

describe('EditorialComponent', () => {
  let fixture: ComponentFixture<EditorialComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EditorialComponent],
    }).compileComponents();
    fixture = TestBed.createComponent(EditorialComponent);
    fixture.detectChanges();
  });

  const host = () => fixture.nativeElement as HTMLElement;

  it('presenta la historia de la marca, imágenes y cifras', () => {
    const text = host().textContent ?? '';
    expect(text).toContain('Nuestra filosofía');
    expect(text).toContain('Nacimos en 2016');
    expect(text).toContain('Materiales certificados y de origen trazable');
    expect(text).toContain('Producción local en talleres de Bogotá');
    expect(text).toContain('Series limitadas para evitar excedentes');

    expect(text).toContain('10');
    expect(text).toContain('años');
    expect(text).toContain('Diseñando en Bogotá');
    expect(text).toContain('98');
    expect(text).toContain('Clientes que recomiendan');
    expect(text).toContain('30');
    expect(text).toContain('días');
    expect(text).toContain('Para cambiar o devolver');
    expect(text).toContain('12k+');
    expect(text).toContain('Clientes felices');
  });

  it('incluye las imágenes con texto alternativo y el enlace al contacto', () => {
    const images = Array.from(host().querySelectorAll<HTMLImageElement>('img'));
    expect(images).toHaveLength(2);
    expect(images.map((image) => image.alt)).toEqual([
      'Interior del atelier MAREA en Bogotá',
      'Detalle de prendas y accesorios MAREA',
    ]);
    expect(images.every((image) => image.getAttribute('loading') === 'lazy')).toBe(true);

    const link = host().querySelector<HTMLAnchorElement>('a[href="#contacto"]');
    expect(link?.textContent?.trim()).toBe('Conoce el atelier');
    expect(host().querySelector('section#nosotros')).toBeTruthy();
  });
});
