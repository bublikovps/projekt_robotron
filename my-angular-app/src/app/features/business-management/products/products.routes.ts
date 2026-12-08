import { Routes } from '@angular/router';

import { ProductsComponent }
from './components/products.component';

import { permissionGuard }
from '../../../core/guards/permission.guard';

import { passwordChangeGuard }
from '../../../core/guards/password-change.guard';

export const PRODUCTS_ROUTES: Routes = [

  {
    path: 'business-management/products',

    component: ProductsComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'PRODUCT_READ'
      ]
    }
  }

];