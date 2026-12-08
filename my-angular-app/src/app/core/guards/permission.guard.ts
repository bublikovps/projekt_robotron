import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { map, catchError, of } from 'rxjs';

import { AuthService } from '../services/auth.service';

export const permissionGuard: CanActivateFn = (route) => {

  const authService = inject(AuthService);
  const router = inject(Router);

  const requiredPermissions =
    route.data['requiredPermissions'] as string[];

  return authService
    .getCurrentUser()
    .pipe(

      map(user => {

        const permissions =
          user.permissions ?? [];

        const allowed =
          requiredPermissions.every(
            permission =>
              permissions.includes(
                permission
              )
          );

        if (allowed) {
          return true;
        }

        router.navigate(['/dashboard']);

        return false;

      }),

      catchError(() => {

        router.navigate(['/']);

        return of(false);

      })

    );

};