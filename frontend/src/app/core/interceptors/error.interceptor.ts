import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService } from '../services/auth.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const snackBar = inject(MatSnackBar);
  const authService = inject(AuthService);

  return next(req).pipe(
    catchError(error => {
      switch (error.status) {
        case 401:
          authService.logout();
          snackBar.open('Session expired. Please login again.', 'Close', { duration: 3000 });
          break;
        case 403:
          snackBar.open('Access denied.', 'Close', { duration: 3000 });
          break;
        case 404:
          snackBar.open('Resource not found.', 'Close', { duration: 3000 });
          break;
        case 409:
          snackBar.open(error.error?.message || 'Duplicate entry.', 'Close', { duration: 3000 });
          break;
        case 0:
          snackBar.open('No connection to server.', 'Close', { duration: 3000 });
          break;
        default:
          if (error.status >= 500) {
            snackBar.open('Server error. Please try again.', 'Close', { duration: 3000 });
          }
      }
      return throwError(() => error);
    })
  );
};
