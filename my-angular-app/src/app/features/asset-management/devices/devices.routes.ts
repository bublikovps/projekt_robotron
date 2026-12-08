import { Routes } from '@angular/router';

import { DevicesComponent }
from './components/devices.component';

import { permissionGuard }
from '../../../core/guards/permission.guard';

import { passwordChangeGuard }
from '../../../core/guards/password-change.guard';

export const DEVICES_ROUTES: Routes = [

  {
    path: 'asset-management/devices',

    component: DevicesComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'DEVICE_READ'
      ]
    }
  }

];