import { Component } from '@angular/core';

@Component({
  selector: 'app-editorial',
  templateUrl: './editorial.component.html',
})
export class EditorialComponent {
  protected readonly stats = [
    { value: '10', suffix: 'años', label: 'Diseñando en Bogotá' },
    { value: '98', suffix: '%', label: 'Clientes que recomiendan' },
    { value: '30', suffix: 'días', label: 'Para cambiar o devolver' },
  ];
}
