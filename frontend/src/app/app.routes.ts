import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: '/auth/login', pathMatch: 'full' },
  {
    path: 'auth',
    children: [
      {
        path: 'login',
        loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
      },
      {
        path: 'register',
        loadComponent: () => import('./features/auth/register/register.component').then(m => m.RegisterComponent)
      }
    ]
  },
  {
    path: 'admin',
    canActivate: [authGuard],
    data: { role: 'ADMIN' },
    children: [
      {
        path: '',
        loadComponent: () => import('./features/admin/dashboard/dashboard.component').then(m => m.AdminDashboardComponent)
      },
      {
        path: 'search',
        loadComponent: () => import('./features/admin/search/search.component').then(m => m.SearchProductsComponent)
      },
      {
        path: 'products',
        loadComponent: () => import('./features/admin/manage/manage.component').then(m => m.ManageProductsComponent)
      }
    ]
  },
  {
    path: 'user',
    canActivate: [authGuard],
    data: { role: 'USER' },
    children: [
      {
        path: '',
        redirectTo: 'products',
        pathMatch: 'full'
      },
      {
        path: 'products',
        loadComponent: () => import('./features/user/product-list/product-list.component').then(m => m.ProductListComponent)
      },
      {
        path: 'products/:id',
        loadComponent: () => import('./features/user/product-detail/product-detail.component').then(m => m.ProductDetailComponent)
      },
      {
        path: 'shopping-list',
        loadComponent: () => import('./features/shopping-list/shopping-list.component').then(m => m.ShoppingListComponent)
      }
    ]
  },
  {
    path: 'unauthorized',
    loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  { path: '**', redirectTo: '/auth/login' }
];
