import { Routes } from '@angular/router';

import { ContractsComponent }
from './components/contracts.component';

import { permissionGuard }
from '../../../core/guards/permission.guard';

import { passwordChangeGuard }
from '../../../core/guards/password-change.guard';

export const CONTRACTS_ROUTES: Routes = [

  {
    path: 'asset-management/contracts',

    component: ContractsComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'CONTRACT_READ'
      ]
    }
  }

];