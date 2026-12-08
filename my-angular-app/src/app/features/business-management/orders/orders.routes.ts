import { Routes } from '@angular/router';

import { OrdersComponent }
from './components/orders.component';

import { permissionGuard }
from '../../../core/guards/permission.guard';

import { passwordChangeGuard }
from '../../../core/guards/password-change.guard';

export const ORDERS_ROUTES: Routes = [

  {
    path: 'business-management/orders',

    component: OrdersComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'ORDER_READ'
      ]
    }
  }

];