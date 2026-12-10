import { Routes } from '@angular/router';

import { CATEGORIES_ROUTES } from './categories/categories.routes';
import { PRODUCTS_ROUTES } from './products/products.routes';
import { REPORTS_ROUTES } from './reports/reports.routes';
import { ORDERS_ROUTES } from './orders/orders.routes';

import { roleGuard } from '../../core/guards/role.guard';
import { permissionGuard } from '../../core/guards/permission.guard';
import { passwordChangeGuard } from '../../core/guards/password-change.guard';

import { BusinessManagementComponent } from './business-management/business-management.component';

export const BUSINESS_MANAGEMENT_ROUTES: Routes = [
  {
    path: 'business-management',
    component: BusinessManagementComponent,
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
        'CATEGORY_READ',
        'PRODUCT_READ',
        'ORDER_READ',
        'REPORT_VIEW'
      ]
    }
  },

  ...CATEGORIES_ROUTES,
  ...PRODUCTS_ROUTES,
  ...REPORTS_ROUTES,
  ...ORDERS_ROUTES
];
