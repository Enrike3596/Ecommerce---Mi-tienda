import { Component } from '@angular/core';
import { CatalogComponent } from './sections/catalog/catalog.component';
import { ContactComponent } from './sections/contact/contact.component';
import { EditorialComponent } from './sections/editorial/editorial.component';
import { HeroComponent } from './sections/hero/hero.component';
import { ReviewsComponent } from './sections/reviews/reviews.component';

@Component({
  selector: 'app-home',
  imports: [HeroComponent, CatalogComponent, EditorialComponent, ReviewsComponent, ContactComponent],
  templateUrl: './home.component.html',
})
export class HomeComponent {
  protected readonly benefits = [
    {
      icon: 'truck',
      title: 'Envío gratis',
      text: 'En compras superiores a $500.000',
    },
    {
      icon: 'return',
      title: 'Devoluciones fáciles',
      text: '30 días para cambiar de opinión',
    },
    {
      icon: 'shield',
      title: 'Pago 100% seguro',
      text: 'Tarjetas, PSE y Nequi',
    },
    {
      icon: 'chat',
      title: 'Asesoría real',
      text: 'Te ayudamos a elegir tu talla',
    },
  ];

  protected readonly values = [
    'Diseñado en Bogotá',
    'Tejidos certificados',
    'Series limitadas',
    'Hecho para durar',
    'Envíos a todo el país',
  ];
}
