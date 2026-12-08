import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, catchError, finalize, tap, throwError } from 'rxjs';
import { ApiMessageResponse } from '../models/api-message-response.model';
import { UserProfileResponse } from '../models/user-profile-response.model';
import { CurrentUserResponse } from '../models/current-user-response.model';
import { RegisterRequest } from '../models/register-request.model';
import { LoginRequest } from '../models/login-request.model';
import { AuthResponse } from '../models/auth-response.model';
import { ChangePasswordRequest } from '../models/change-password-request.model';
import { ResetPasswordRequest } from '../models/reset-password-request.model';
import { CustomerProfileUpdateRequest } from '../models/customer-profile-update-request.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly apiUrl = '/api/auth';
  private readonly options = { withCredentials: true };

  private currentUserSubject = new BehaviorSubject<CurrentUserResponse | null>(null);
  currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {}

  register(data: RegisterRequest): Observable<ApiMessageResponse> {
    return this.http.post<ApiMessageResponse>(`${this.apiUrl}/register`, data, this.options);
  }

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, credentials, this.options);
  }

  getProfile(): Observable<UserProfileResponse> {
    return this.http.get<UserProfileResponse>(`${this.apiUrl}/profile`, this.options);
  }

  getCurrentUser(): Observable<CurrentUserResponse> {
    return this.http.get<CurrentUserResponse>(`${this.apiUrl}/me`, this.options);
  }

  loadCurrentUser(): Observable<CurrentUserResponse> {
    return this.getCurrentUser().pipe(
      tap(user => this.currentUserSubject.next(user)),
      catchError(err => {
        this.currentUserSubject.next(null);
        return throwError(() => err);
      })
    );
  }

  getCurrentUserValue(): CurrentUserResponse | null {
    return this.currentUserSubject.value;
  }

  isAuthenticated(): boolean {
    return this.currentUserSubject.value !== null;
  }

  hasPermission(permission: string): boolean {
    return (this.currentUserSubject.value?.permissions ?? []).includes(permission);
  }

  hasAnyPermission(permissions: string[]): boolean {
    const userPermissions = this.currentUserSubject.value?.permissions ?? [];
    return permissions.some(permission => userPermissions.includes(permission));
  }

  hasAllPermissions(permissions: string[]): boolean {
    const userPermissions = this.currentUserSubject.value?.permissions ?? [];
    return permissions.every(permission => userPermissions.includes(permission));
  }

  clearCurrentUser(): void {
    this.currentUserSubject.next(null);
  }

  logoutRequest(): Observable<ApiMessageResponse> {
    return this.http.post<ApiMessageResponse>(`${this.apiUrl}/logout`, {}, this.options);
  }

  logout(): void {
    this.logoutRequest()
      .pipe(finalize(() => this.clearCurrentUser()))
      .subscribe({ error: () => {} });
  }

  changePassword(data: ChangePasswordRequest): Observable<ApiMessageResponse> {
    return this.http.put<ApiMessageResponse>(`${this.apiUrl}/change-password`, data, this.options);
  }

  sendForgotPasswordLink(email: string): Observable<ApiMessageResponse> {
    return this.http.post<ApiMessageResponse>(`${this.apiUrl}/forgot-password`, { email }, this.options);
  }

  resetPassword(data: ResetPasswordRequest): Observable<ApiMessageResponse> {
    return this.http.post<ApiMessageResponse>(`${this.apiUrl}/reset-password`, data, this.options);
  }

  updateProfile(data: CustomerProfileUpdateRequest): Observable<ApiMessageResponse> {
    return this.http.put<ApiMessageResponse>(`${this.apiUrl}/profile`, data, this.options);
  }
}
