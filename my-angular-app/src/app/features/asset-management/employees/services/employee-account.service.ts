import { Injectable } from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { Observable } from 'rxjs';

import { ApiMessageResponse }
from '../../../../core/models/api-message-response.model';
import { CreateEmployeeAccountRequest } from '../models/create-employee-account-request.model';

@Injectable({
  providedIn: 'root'
})
export class EmployeeAccountService {

  private apiUrl =
    '/api/employees';

  constructor(
    private http: HttpClient
  ) {}

  createAccount(
    employeeId: number,
    request: CreateEmployeeAccountRequest
  ): Observable<ApiMessageResponse> {

    return this.http.post<ApiMessageResponse>(
      `${this.apiUrl}/${employeeId}/account`,
      request
    );

  }

  lockAccount(
    employeeId: number
  ): Observable<ApiMessageResponse> {

    return this.http.put<ApiMessageResponse>(
      `${this.apiUrl}/${employeeId}/account/lock`,
      {}
    );

  }

  unlockAccount(
    employeeId: number
  ): Observable<ApiMessageResponse> {

    return this.http.put<ApiMessageResponse>(
      `${this.apiUrl}/${employeeId}/account/unlock`,
      {}
    );

  }

  forcePasswordChange(
    employeeId: number
  ): Observable<ApiMessageResponse> {

    return this.http.put<ApiMessageResponse>(
      `${this.apiUrl}/${employeeId}/account/force-password-change`,
      {}
    );

  }

  resetPassword(
    employeeId: number
  ): Observable<ApiMessageResponse> {

    return this.http.put<ApiMessageResponse>(
      `${this.apiUrl}/${employeeId}/account/reset-password`,
      {}
    );

  }

  unlinkAccount(
    employeeId: number
  ): Observable<ApiMessageResponse> {

    return this.http.delete<ApiMessageResponse>(
      `${this.apiUrl}/${employeeId}/account`
    );

  }

}