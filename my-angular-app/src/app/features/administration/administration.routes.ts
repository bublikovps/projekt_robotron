import { Routes } from '@angular/router';

import { AdministrationComponent } from './administration.component';

import { permissionGuard } from '../../core/guards/permission.guard';
import { passwordChangeGuard } from '../../core/guards/password-change.guard';

export const ADMINISTRATION_ROUTES: Routes = [

  {
    path: 'admin',

    component: AdministrationComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'USER_READ'
      ]
    }
  }

];