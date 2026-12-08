import {
  Injectable
} from '@angular/core';

import {
  HttpClient
} from '@angular/common/http';

import {
  Observable
} from 'rxjs';

export interface RoleData {

  id: number;

  name: string;

  description: string;

  permissionsCount: number;

}

export interface PermissionData {

  id: number;

  name: string;

  description: string;

}

@Injectable({
  providedIn: 'root'
})
export class AdminSecurityService {

  private apiUrl =
    '/api/admin/security';

  constructor(
    private http: HttpClient
  ) {}

  getRoles():
  Observable<RoleData[]> {

    return this.http.get<
      RoleData[]
    >(
      `${this.apiUrl}/roles`,
      {
        withCredentials: true
      }
    );

  }

  getPermissions():
  Observable<
    PermissionData[]
  > {

    return this.http.get<
      PermissionData[]
    >(
      `${this.apiUrl}/permissions`,
      {
        withCredentials: true
      }
    );

  }

}