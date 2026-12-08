import { Routes } from '@angular/router';

import { EmployeesComponent }
from './components/employees.component';

import { permissionGuard }
from '../../../core/guards/permission.guard';

import { passwordChangeGuard }
from '../../../core/guards/password-change.guard';

export const EMPLOYEES_ROUTES: Routes = [

  {
    path: 'asset-management/employees',

    component: EmployeesComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'EMPLOYEE_READ'
      ]
    }
  }

];