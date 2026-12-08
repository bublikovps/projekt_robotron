import { Routes } from '@angular/router';

import { CATEGORIES_ROUTES } from './categories/categories.routes';
import { PRODUCTS_ROUTES } from './products/products.routes';
import { REPORTS_ROUTES } from './reports/reports.routes';
import { ORDERS_ROUTES } from './orders/orders.routes';

import { permissionGuard } from '../../core/guards/permission.guard';
import { passwordChangeGuard } from '../../core/guards/password-change.guard';

import { BusinessManagementComponent } from './business-management/business-management.component';

export const BUSINESS_MANAGEMENT_ROUTES: Routes = [

  {
    path: 'business-management',

    component: BusinessManagementComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'PRODUCT_READ'
      ]
    }
  },

  ...CATEGORIES_ROUTES,

  ...PRODUCTS_ROUTES,

  ...REPORTS_ROUTES,

  ...ORDERS_ROUTES

];