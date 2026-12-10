import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { map, catchError, of } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const permissionGuard: CanActivateFn = (route) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const requiredPermissions = route.data['requiredPermissions'] as string[] | undefined;
  const anyPermissions = route.data['anyPermissions'] as string[] | undefined;

  return authService.getCurrentUser().pipe(
    map(user => {
      const permissions = user.permissions ?? [];

      const hasAllRequired =
        !requiredPermissions ||
        requiredPermissions.length === 0 ||
        requiredPermissions.every(permission => permissions.includes(permission));

      const hasAnyRequired =
        !anyPermissions ||
        anyPermissions.length === 0 ||
        anyPermissions.some(permission => permissions.includes(permission));

      if (hasAllRequired && hasAnyRequired) {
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
