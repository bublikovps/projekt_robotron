import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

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

export interface RolePermissionData {
  id: number;
  name: string;
  description: string;
  assigned: boolean;
}

export interface RolePermissionUpdateRequest {
  permissionIds: number[];
}

@Injectable({
  providedIn: 'root'
})
export class AdminSecurityService {
  private readonly apiUrl = '/api/admin/security';
  private readonly options = { withCredentials: true };

  constructor(private http: HttpClient) {}

  getRoles(): Observable<RoleData[]> {
    return this.http.get<RoleData[]>(`${this.apiUrl}/roles`, this.options);
  }

  getPermissions(): Observable<PermissionData[]> {
    return this.http.get<PermissionData[]>(`${this.apiUrl}/permissions`, this.options);
  }

  getRolePermissions(roleId: number): Observable<RolePermissionData[]> {
    return this.http.get<RolePermissionData[]>(`${this.apiUrl}/roles/${roleId}/permissions`, this.options);
  }

  updateRolePermissions(roleId: number, request: RolePermissionUpdateRequest): Observable<{ message: string }> {
    return this.http.put<{ message: string }>(`${this.apiUrl}/roles/${roleId}/permissions`, request, this.options);
  }
}
