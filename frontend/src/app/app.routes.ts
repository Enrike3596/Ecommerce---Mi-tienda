import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    title: 'MAREA Atelier — Moda atemporal hecha para durar',
    loadComponent: () => import('./features/home/home.component').then((m) => m.HomeComponent),
  },
  { path: '**', redirectTo: '' },
];
