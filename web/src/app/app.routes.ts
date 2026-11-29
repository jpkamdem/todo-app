import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./pages/home/home').then((m) => m.Home)
  },
  {
    path: 'auth',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/auth/auth').then((m) => m.Auth)
  },
  {
    path: 'tasks',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/tasks/tasks').then((m) => m.Tasks)
  },
  {
    path: 'auth',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/auth/auth').then((m) => m.Auth)
  },
  {
    path: 'profil',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/profile/profile').then((m) => m.Profile)
  },
  {
    path: '**',
    loadComponent: () => import('./pages/not-found/not-found').then((m) => m.NotFound)
  }
];
