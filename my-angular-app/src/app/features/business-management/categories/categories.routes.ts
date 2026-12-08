import { Routes } from '@angular/router';

import { CategoriesComponent }
from './components/categories.component';

import { permissionGuard }
from '../../../core/guards/permission.guard';

import { passwordChangeGuard }
from '../../../core/guards/password-change.guard';

export const CATEGORIES_ROUTES: Routes = [

  {
    path: 'business-management/categories',

    component: CategoriesComponent,

    canActivate: [
      passwordChangeGuard,
      permissionGuard
    ],

    data: {
      requiredPermissions: [
        'CATEGORY_READ'
      ]
    }
  }

];