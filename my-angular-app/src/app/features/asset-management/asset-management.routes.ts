import { Routes } from '@angular/router';

import { AssetManagementComponent } from './asset-management/asset-management.component';
import { DEPARTMENTS_ROUTES } from './departments/departments.routes';
import { EMPLOYEES_ROUTES } from './employees/employees.routes';
import { CONTRACTS_ROUTES } from './contracts/contracts.routes';
import { DEVICES_ROUTES } from './devices/devices.routes';

import { roleGuard } from '../../core/guards/role.guard';
import { permissionGuard } from '../../core/guards/permission.guard';
import { passwordChangeGuard } from '../../core/guards/password-change.guard';

import { ReportsComponent } from './reports/reports.component';

export const ASSET_MANAGEMENT_ROUTES: Routes = [
  {
    path: 'asset-management',
    component: AssetManagementComponent,
    canActivate: [
      passwordChangeGuard,
      roleGuard,
      permissionGuard
    ],
    data: {
      expectedRoles: [
        'ROLE_MANAGER',
        'ROLE_ADMIN',
        'ROLE_DIRECTOR'
      ],
      anyPermissions: [
        'EMPLOYEE_READ',
        'DEPARTMENT_READ',
        'CONTRACT_READ',
        'DEVICE_READ',
        'LICENSE_READ',
        'ASSIGNMENT_READ',
        'LICENSE_ASSIGNMENT_READ'
      ]
    }
  },

  {
    path: 'asset-management/reports',
    component: ReportsComponent,
    canActivate: [
      passwordChangeGuard,
      roleGuard,
      permissionGuard
    ],
    data: {
      expectedRoles: [
        'ROLE_MANAGER',
        'ROLE_ADMIN',
        'ROLE_DIRECTOR'
      ],
      requiredPermissions: [
        'REPORT_VIEW'
      ]
    }
  },

  ...DEPARTMENTS_ROUTES,
  ...EMPLOYEES_ROUTES,
  ...CONTRACTS_ROUTES,
  ...DEVICES_ROUTES
];
