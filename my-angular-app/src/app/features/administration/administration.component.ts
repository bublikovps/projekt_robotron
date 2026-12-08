import { Component, OnInit, ChangeDetectorRef, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminService, AdminUserData } from '../../core/services/admin.service';
import { AdminSecurityService, RoleData, PermissionData } from '../../core/services/admin-security.service';
import { AuthService } from '../../core/services/auth.service';
import { EmployeeService } from '../asset-management/employees/services/employee.service';
import { EmployeeDetailsResponse } from '../asset-management/employees/models/employee-details-response.model';

type AdminArea = 'users' | 'customers' | 'roles' | 'permissions';

@Component({
  selector: 'app-administration',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './administration.component.html',
  styleUrls: ['./administration.component.css']
})
export class AdministrationComponent implements OnInit {
  users: AdminUserData[] = [];
  filteredUsers: AdminUserData[] = [];
  roles: RoleData[] = [];
  permissions: PermissionData[] = [];

  selectedArea: AdminArea = 'users';
  searchTerm = '';
  errorMessage = '';
  successMessage = '';
  isLoading = false;
  currentRole = '';

  openMenuId: number | null = null;
  pendingAccountsCount = 0;
  showUserDetailsDialog = false;
  selectedUserDetails: EmployeeDetailsResponse | null = null;

  constructor(
    private adminService: AdminService,
    private adminSecurityService: AdminSecurityService,
    private authService: AuthService,
    private employeeService: EmployeeService,
    private cdr: ChangeDetectorRef
  ) {}

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    const target = event.target as HTMLElement;
    if (!target.closest('.enterprise-actions')) {
      this.openMenuId = null;
    }
  }

  toggleMenu(userId: number): void {
    this.openMenuId = this.openMenuId === userId ? null : userId;
  }

  closeMenu(): void {
    this.openMenuId = null;
  }

  ngOnInit(): void {
    this.authService.getCurrentUser().subscribe({
      next: user => {
        this.currentRole = user.role;
        if (user.role === 'ROLE_ADMIN' || user.role === 'ROLE_DIRECTOR') {
          this.loadUsers();
          this.loadPendingAccountsCount();
        } else {
          this.errorMessage = 'Zugriff verweigert.';
          this.cdr.detectChanges();
        }
      },
      error: () => {
        this.errorMessage = 'Zugriff verweigert.';
        this.cdr.detectChanges();
      }
    });
  }

  loadPendingAccountsCount(): void {
    this.employeeService.getPendingAccountsCount().subscribe({
      next: res => {
        this.pendingAccountsCount = res.count;
        this.cdr.detectChanges();
      }
    });
  }

  showPendingAccounts(): void {
    this.selectedArea = 'users';
    this.searchTerm = '';
    this.filterUsers();
  }

  viewUserDetails(user: AdminUserData): void {
    this.closeMenu();
    if (!user.employeeId) {
      this.errorMessage = 'Kein Mitarbeiter verknüpft.';
      return;
    }

    this.employeeService.getEmployeeDetails(user.employeeId).subscribe({
      next: details => {
        this.selectedUserDetails = details;
        this.showUserDetailsDialog = true;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Benutzerdetails konnten nicht geladen werden.';
        this.cdr.detectChanges();
      }
    });
  }

  closeUserDetails(): void {
    this.showUserDetailsDialog = false;
    this.selectedUserDetails = null;
  }

  selectArea(area: AdminArea): void {
    this.selectedArea = area;
    this.closeMenu();
    this.errorMessage = '';
    this.successMessage = '';

    if (area === 'users' || area === 'customers') {
      this.filterUsers();
    } else if (area === 'roles') {
      this.loadRoles();
    } else if (area === 'permissions') {
      this.loadPermissions();
    }
  }

  loadUsers(): void {
    this.adminService.getAllUsers().subscribe({
      next: data => {
        this.users = data;
        this.filterUsers();
        this.cdr.detectChanges();
      },
      error: err => {
        this.errorMessage = err.error?.error || 'Fehler beim Laden.';
        this.cdr.detectChanges();
      }
    });
  }

  loadRoles(): void {
    this.adminSecurityService.getRoles().subscribe({
      next: data => {
        this.roles = data;
        this.cdr.detectChanges();
      },
      error: err => {
        this.errorMessage = err.error?.error || 'Rollen konnten nicht geladen werden.';
        this.cdr.detectChanges();
      }
    });
  }

  loadPermissions(): void {
    this.adminSecurityService.getPermissions().subscribe({
      next: data => {
        this.permissions = data;
        this.cdr.detectChanges();
      },
      error: err => {
        this.errorMessage = err.error?.error || 'Berechtigungen konnten nicht geladen werden.';
        this.cdr.detectChanges();
      }
    });
  }

  filterUsers(): void {
    const term = this.searchTerm.toLowerCase().trim();

    let result = this.users.filter(user =>
      this.selectedArea === 'customers'
        ? user.role === 'ROLE_CUSTOMER'
        : user.role !== 'ROLE_CUSTOMER'
    );

    if (term) {
      result = result.filter(user =>
        user.login.toLowerCase().includes(term) ||
        user.email.toLowerCase().includes(term)
      );
    }

    this.filteredUsers = result;
  }

  onBlockUser(userId: number): void {
    this.closeMenu();
    this.adminService.blockUser(userId).subscribe({
      next: () => {
        this.successMessage = 'Benutzer wurde gesperrt.';
        this.errorMessage = '';
        this.loadUsers();
      }
    });
  }

  onUnblockUser(userId: number): void {
    this.closeMenu();
    this.adminService.unblockUser(userId).subscribe({
      next: () => {
        this.successMessage = 'Benutzer wurde entsperrt.';
        this.errorMessage = '';
        this.loadUsers();
      }
    });
  }

  onDeleteUser(userId: number): void {
    this.closeMenu();
    if (!confirm('Benutzer endgültig löschen?')) return;

    this.adminService.deleteUser(userId).subscribe({
      next: () => {
        this.successMessage = 'Benutzer gelöscht.';
        this.errorMessage = '';
        this.loadUsers();
      },
      error: err => {
        this.errorMessage = err.error?.error || 'Löschen fehlgeschlagen.';
      }
    });
  }

  onAnonymizeUser(userId: number): void {
    this.closeMenu();
    if (!confirm('Benutzer DSGVO-konform anonymisieren?')) return;

    this.adminService.anonymizeUser(userId).subscribe({
      next: res => {
        this.successMessage = res.message;
        this.errorMessage = '';
        this.loadUsers();
      },
      error: err => {
        this.errorMessage = err.error?.error || 'Anonymisierung fehlgeschlagen.';
        this.cdr.detectChanges();
      }
    });
  }

  isDirector(): boolean {
    return this.currentRole === 'ROLE_DIRECTOR';
  }

  canAnonymize(user: AdminUserData): boolean {
    return user.role === 'ROLE_CUSTOMER' && !user.anonymized;
  }

  canDelete(user: AdminUserData): boolean {
    return user.canDelete;
  }

  getStatusLabel(user: AdminUserData): string {
    if (user.anonymized) return 'Anonymisiert';
    return user.active ? 'Aktiv' : 'Gesperrt';
  }

  getRoleLabel(role: string): string {
    const labels: Record<string, string> = {
      ROLE_DIRECTOR: 'Director',
      ROLE_ADMIN: 'Administrator',
      ROLE_MANAGER: 'Manager',
      ROLE_CUSTOMER: 'Customer'
    };
    return labels[role] ?? role;
  }

  getPasswordStatus(user: AdminUserData): string {
    return user.passwordChangeRequired ? 'Änderung erforderlich' : 'OK';
  }
}
