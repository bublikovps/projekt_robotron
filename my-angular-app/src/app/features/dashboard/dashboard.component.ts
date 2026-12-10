import { Component, DestroyRef, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  private readonly destroyRef = inject(DestroyRef);

  login = '';
  role = '';
  passwordChangeRequired = false;

  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    this.authService.currentUser$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(user => {
        this.login = user?.login ?? '';
        this.role = user?.role ?? '';
        this.passwordChangeRequired = user?.passwordChangeRequired ?? false;
      });
  }

  hasPermission(permission: string): boolean {
    return this.authService.hasPermission(permission);
  }

  hasAnyPermission(permissions: string[]): boolean {
    return this.authService.hasAnyPermission(permissions);
  }

  getRoleDisplayName(): string {
    const labels: Record<string, string> = {
      ROLE_DIRECTOR: 'Director',
      ROLE_ADMIN: 'Administrator',
      ROLE_MANAGER: 'Manager',
      ROLE_CUSTOMER: 'Customer'
    };
    return labels[this.role] ?? 'User';
  }
}
