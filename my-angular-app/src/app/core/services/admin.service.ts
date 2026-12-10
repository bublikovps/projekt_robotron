import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AdminUserData {
  id: number;
  login: string;
  email: string;
  role: string;
  active: boolean;
  createdAt: string;
  customerType?: string | null;
  companyName?: string | null;
  ustIdnr?: string | null;
  accountBalance?: number | null;
  canDelete: boolean;
  anonymized: boolean;
  passwordChangeRequired: boolean;
  employeeId?: number | null;
  employeeNumber?: string | null;
  departmentName?: string | null;
}

export interface UserPermissionData {
  id: number;
  name: string;
  description: string;
  inherited: boolean;
  overrideEffect: 'GRANT' | 'DENY' | null;
  effective: boolean;
}

export interface UserPermissionUpdateRequest {
  overrides: { permissionId: number; effect: 'GRANT' | 'DENY' }[];
}

export interface AuditLogData {
  id: number;
  createdAt: string;
  actorLogin: string;
  module: string;
  action: string;
  targetType?: string | null;
  targetId?: string | null;
  details?: string | null;
  ipAddress?: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private readonly apiUrl = '/api/admin/users';
  private readonly options = { withCredentials: true };

  constructor(private http: HttpClient) {}

  getAllUsers(): Observable<AdminUserData[]> {
    return this.http.get<AdminUserData[]>(this.apiUrl, this.options);
  }

  getAuditLogs(): Observable<AuditLogData[]> {
    return this.http.get<AuditLogData[]>('/api/admin/audit-logs', this.options);
  }

  changeUserRole(userId: number, newRoleName: string): Observable<{ message: string }> {
    return this.http.put<{ message: string }>(`${this.apiUrl}/${userId}/role`, { newRoleName }, this.options);
  }

  getUserPermissions(userId: number): Observable<UserPermissionData[]> {
    return this.http.get<UserPermissionData[]>(`${this.apiUrl}/${userId}/permissions`, this.options);
  }

  updateUserPermissions(userId: number, request: UserPermissionUpdateRequest): Observable<{ message: string }> {
    return this.http.put<{ message: string }>(`${this.apiUrl}/${userId}/permissions`, request, this.options);
  }

  blockUser(userId: number): Observable<{ message: string }> {
    return this.http.put<{ message: string }>(`${this.apiUrl}/${userId}/block`, {}, this.options);
  }

  unblockUser(userId: number): Observable<{ message: string }> {
    return this.http.put<{ message: string }>(`${this.apiUrl}/${userId}/unblock`, {}, this.options);
  }

  anonymizeUser(userId: number): Observable<{ message: string }> {
    return this.http.put<{ message: string }>(`${this.apiUrl}/${userId}/anonymize`, {}, this.options);
  }

  deleteUser(userId: number): Observable<{ message: string }> {
    return this.http.delete<{ message: string }>(`${this.apiUrl}/${userId}`, this.options);
  }
}
