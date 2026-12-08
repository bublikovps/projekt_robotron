import { Routes } from '@angular/router';

import { InventoryValueComponent }
from './inventory-value/inventory-value.component';

import { LowStockComponent }
from './low-stock/low-stock.component';

import { ProductMarginComponent }
from './product-margin/product-margin.component';

import { SupplierInventoryComponent }
from './supplier-inventory/supplier-inventory.component';

import { permissionGuard }
from '../../../core/guards/permission.guard';

import { passwordChangeGuard }
from '../../../core/guards/password-change.guard';

export const REPORTS_ROUTES: Routes = [

  {
    path: 'business-management/analytics/inventory-value',

    component: InventoryValueComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'BUSINESS_REPORTS_READ'
      ]
    }
  },

  {
    path: 'business-management/analytics/low-stock',

    component: LowStockComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'BUSINESS_REPORTS_READ'
      ]
    }
  },

  {
    path: 'business-management/analytics/product-margin',

    component: ProductMarginComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'BUSINESS_REPORTS_READ'
      ]
    }
  },

  {
    path: 'business-management/analytics/supplier-inventory',

    component: SupplierInventoryComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'BUSINESS_REPORTS_READ'
      ]
    }
  }

];