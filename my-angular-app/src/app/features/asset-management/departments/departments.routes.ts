import { Routes } from '@angular/router';

import { DepartmentsComponent }
from './components/departments.component';

import { permissionGuard }
from '../../../core/guards/permission.guard';

import { passwordChangeGuard }
from '../../../core/guards/password-change.guard';

export const DEPARTMENTS_ROUTES: Routes = [

  {
    path: 'asset-management/departments',

    component: DepartmentsComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'DEPARTMENT_READ'
      ]
    }
  }

];