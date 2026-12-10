import { Component, OnInit, ChangeDetectorRef, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminService, AdminUserData, UserPermissionData, AuditLogData } from '../../core/services/admin.service';
import { AdminSecurityService, RoleData, PermissionData, RolePermissionData } from '../../core/services/admin-security.service';
import { AuthService } from '../../core/services/auth.service';
import { EmployeeService } from '../asset-management/employees/services/employee.service';
import { EmployeeDetailsResponse } from '../asset-management/employees/models/employee-details-response.model';
import { BreadcrumbComponent, BreadcrumbItem } from '../../shared/components/breadcrumb/breadcrumb.component';
import { Router } from '@angular/router';

type AdminArea = 'users' | 'customers' | 'roles' | 'permissions' | 'audit';
type PermissionFilterMode = 'ALL' | 'OVERRIDES' | 'GRANT' | 'DENY';

interface JobProfileTemplate {
  key: string;
  label: string;
  prefixes: string[];
  exactPermissions: string[];
}

@Component({
  selector: 'app-administration',
  standalone: true,
  imports: [CommonModule, FormsModule, BreadcrumbComponent],
  templateUrl: './administration.component.html',
  styleUrls: ['./administration.component.css']
})
export class AdministrationComponent implements OnInit {
  users: AdminUserData[] = [];
  filteredUsers: AdminUserData[] = [];
  roles: RoleData[] = [];
  permissions: PermissionData[] = [];
  auditLogs: AuditLogData[] = [];
  filteredAuditLogs: AuditLogData[] = [];

  selectedArea: AdminArea = 'users';
  searchTerm = '';
  auditSearchTerm = '';
  auditModuleFilter = 'ALL';
  errorMessage = '';
  successMessage = '';
  isLoading = false;
  currentRole = '';
  currentUserId: number | null = null;

  openMenuId: number | null = null;
  pendingAccountsCount = 0;
  showUserDetailsDialog = false;
  selectedUserDetails: EmployeeDetailsResponse | null = null;

  showRolePermissionsDialog = false;
  selectedRole: RoleData | null = null;
  rolePermissions: RolePermissionData[] = [];
  rolePermissionSearchTerm = '';
  isSavingRolePermissions = false;

  showUserPermissionsDialog = false;
  selectedPermissionUser: AdminUserData | null = null;
  userPermissions: UserPermissionData[] = [];
  userPermissionSearchTerm = '';
  userPermissionFilter: PermissionFilterMode = 'ALL';
  isSavingUserPermissions = false;

  readonly jobProfiles: JobProfileTemplate[] = [
    {
      key: 'HR',
      label: 'HR-Profil',
      prefixes: ['EMPLOYEE_', 'CONTRACT_'],
      exactPermissions: ['DASHBOARD_VIEW', 'DEPARTMENT_READ']
    },
    {
      key: 'SALES',
      label: 'Sales-Profil',
      prefixes: ['ORDER_', 'CUSTOMER_', 'RETURN_'],
      exactPermissions: ['DASHBOARD_VIEW', 'INVOICE_READ', 'PRODUCT_READ', 'CATEGORY_READ']
    },
    {
      key: 'IT',
      label: 'IT / Asset-Profil',
      prefixes: ['DEVICE_', 'LICENSE_', 'ASSIGNMENT_', 'LICENSE_ASSIGNMENT_'],
      exactPermissions: ['DASHBOARD_VIEW', 'EMPLOYEE_READ', 'DEPARTMENT_READ']
    },
    {
      key: 'FINANCE',
      label: 'Finance / Controlling',
      prefixes: ['REPORT_'],
      exactPermissions: ['DASHBOARD_VIEW', 'INVOICE_READ', 'ORDER_READ', 'CONTRACT_READ']
    },
    {
      key: 'IAM_ADMIN',
      label: 'IAM / Admin-Profil',
      prefixes: ['USER_', 'EMPLOYEE_ACCOUNT_'],
      exactPermissions: ['DASHBOARD_VIEW', 'EMPLOYEE_READ', 'EMPLOYEE_EDIT', 'EMPLOYEE_ARCHIVE', 'ROLE_READ', 'ROLE_EDIT', 'AUDIT_VIEW']
    }
  ];

  constructor(
    private adminService: AdminService,
    private adminSecurityService: AdminSecurityService,
    private authService: AuthService,
    private employeeService: EmployeeService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  get breadcrumbs(): BreadcrumbItem[] {
    const areaLabels: Record<AdminArea, string> = {
      users: 'Benutzer',
      customers: 'Kunden',
      roles: 'Rollen',
      permissions: 'Berechtigungen',
      audit: 'Audit-Log'
    };
    return [
      { label: 'Arbeitsbereich', route: '/dashboard' },
      { label: 'Administration', route: '/admin' },
      { label: areaLabels[this.selectedArea] }
    ];
  }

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
        this.currentUserId = user.id;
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
    this.router.navigate(['/asset-management/employees']);
  }

  canManageUser(user: AdminUserData): boolean {
    if (this.currentUserId !== null && user.id === this.currentUserId) return false;
    if (user.role === 'ROLE_DIRECTOR' && !this.isDirector()) return false;
    if (user.role === 'ROLE_ADMIN' && !this.isDirector()) return false;
    return true;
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

  // === ROLLEN-BERECHTIGUNGEN ===
  openRolePermissions(role: RoleData): void {
    this.selectedRole = role;
    this.rolePermissionSearchTerm = '';
    this.rolePermissions = [];
    this.showRolePermissionsDialog = true;
    this.errorMessage = '';

    this.adminSecurityService.getRolePermissions(role.id).subscribe({
      next: data => {
        this.rolePermissions = data;
        this.cdr.detectChanges();
      },
      error: err => {
        this.errorMessage = err.error?.error || 'Berechtigungen der Rolle konnten nicht geladen werden.';
        this.showRolePermissionsDialog = false;
        this.cdr.detectChanges();
      }
    });
  }

  closeRolePermissions(): void {
    this.showRolePermissionsDialog = false;
    this.selectedRole = null;
    this.rolePermissions = [];
    this.rolePermissionSearchTerm = '';
  }

  get filteredRolePermissions(): RolePermissionData[] {
    const term = this.rolePermissionSearchTerm.toLowerCase().trim();
    if (!term) return this.rolePermissions;
    return this.rolePermissions.filter(
      p => p.name.toLowerCase().includes(term) || (p.description ?? '').toLowerCase().includes(term)
    );
  }

  get assignedRolePermissionsCount(): number {
    return this.rolePermissions.filter(p => p.assigned).length;
  }

  toggleRolePermission(permission: RolePermissionData): void {
    permission.assigned = !permission.assigned;
    this.enforceReadDependency(this.rolePermissions, permission.name, permission.assigned, (p, val) => (p.assigned = val));
  }

  setAllRolePermissions(assigned: boolean): void {
    this.filteredRolePermissions.forEach(p => (p.assigned = assigned));
  }

  saveRolePermissions(): void {
    if (!this.selectedRole || this.isSavingRolePermissions) return;

    this.isSavingRolePermissions = true;
    const permissionIds = this.rolePermissions.filter(p => p.assigned).map(p => p.id);

    this.adminSecurityService.updateRolePermissions(this.selectedRole.id, { permissionIds }).subscribe({
      next: res => {
        this.isSavingRolePermissions = false;
        this.successMessage = res.message || 'Rollenberechtigungen erfolgreich gespeichert.';
        this.errorMessage = '';
        this.closeRolePermissions();
        this.loadRoles();
        this.cdr.detectChanges();
      },
      error: err => {
        this.isSavingRolePermissions = false;
        this.errorMessage = err.error?.error || 'Speichern der Berechtigungen fehlgeschlagen.';
        this.cdr.detectChanges();
      }
    });
  }

  // === BENUTZER-SPEZIFISCHE BERECHTIGUNGEN ===
  openUserPermissions(user: AdminUserData): void {
    this.closeMenu();
    this.selectedPermissionUser = user;
    this.userPermissionSearchTerm = '';
    this.userPermissionFilter = 'ALL';
    this.userPermissions = [];
    this.showUserPermissionsDialog = true;
    this.errorMessage = '';

    this.adminService.getUserPermissions(user.id).subscribe({
      next: data => {
        this.userPermissions = data;
        this.cdr.detectChanges();
      },
      error: err => {
        this.errorMessage = err.error?.error || 'Benutzerberechtigungen konnten nicht geladen werden.';
        this.showUserPermissionsDialog = false;
        this.cdr.detectChanges();
      }
    });
  }

  closeUserPermissions(): void {
    this.showUserPermissionsDialog = false;
    this.selectedPermissionUser = null;
    this.userPermissions = [];
    this.userPermissionSearchTerm = '';
    this.userPermissionFilter = 'ALL';
  }

  setUserPermissionFilter(mode: PermissionFilterMode): void {
    this.userPermissionFilter = mode;
  }

    get filteredUserPermissions(): UserPermissionData[] {
    const term = this.userPermissionSearchTerm.toLowerCase().trim();
    return this.userPermissions.filter(p => {
      const matchesFilter =
        this.userPermissionFilter === 'ALL' ||
        (this.userPermissionFilter === 'OVERRIDES' && p.overrideEffect !== null) ||
        (this.userPermissionFilter === 'GRANT' && p.overrideEffect === 'GRANT') ||
        (this.userPermissionFilter === 'DENY' && p.overrideEffect === 'DENY');

      if (!matchesFilter) return false;
      if (!term) return true;
      return p.name.toLowerCase().includes(term) || (p.description ?? '').toLowerCase().includes(term);
    });
  }

  get effectiveUserPermissionsCount(): number {
    return this.userPermissions.filter(p => p.effective).length;
  }

  get userOverridesCount(): number {
    return this.userPermissions.filter(p => p.overrideEffect !== null).length;
  }

  get userGrantsCount(): number {
    return this.userPermissions.filter(p => p.overrideEffect === 'GRANT').length;
  }

  get userDeniesCount(): number {
    return this.userPermissions.filter(p => p.overrideEffect === 'DENY').length;
  }

  applyJobProfile(profile: JobProfileTemplate): void {
    this.userPermissions.forEach(p => {
      const matchesExact = profile.exactPermissions.includes(p.name);
      const matchesPrefix = profile.prefixes.some(prefix => p.name.startsWith(prefix));
      const isEmployeeAccountPerm = p.name.startsWith('EMPLOYEE_ACCOUNT_');
      const allowEmployeeAccount = profile.key === 'IAM_ADMIN';
      const shouldEnable = (matchesExact || matchesPrefix) && (!isEmployeeAccountPerm || allowEmployeeAccount);
      this.applyUserPermissionState(p, shouldEnable);
    });
  }

  toggleUserPermission(permission: UserPermissionData): void {
    const nextState = !permission.effective;
    this.applyUserPermissionState(permission, nextState);
    this.enforceReadDependency(
      this.userPermissions,
      permission.name,
      nextState,
      (p, val) => this.applyUserPermissionState(p, val)
    );
  }

  resetUserPermissionsToRole(): void {
    this.userPermissions.forEach(p => {
      p.overrideEffect = null;
      p.effective = p.inherited;
    });
  }

  private applyUserPermissionState(permission: UserPermissionData, desiredEffective: boolean): void {
    permission.effective = desiredEffective;
    if (desiredEffective === permission.inherited) {
      permission.overrideEffect = null;
    } else {
      permission.overrideEffect = desiredEffective ? 'GRANT' : 'DENY';
    }
  }

  saveUserPermissions(): void {
    if (!this.selectedPermissionUser || this.isSavingUserPermissions) return;

    this.isSavingUserPermissions = true;
    const overrides = this.userPermissions
      .filter(p => p.overrideEffect !== null)
      .map(p => ({ permissionId: p.id, effect: p.overrideEffect as 'GRANT' | 'DENY' }));

    this.adminService.updateUserPermissions(this.selectedPermissionUser.id, { overrides }).subscribe({
      next: res => {
        this.isSavingUserPermissions = false;
        this.successMessage = res.message || 'Benutzerberechtigungen erfolgreich gespeichert.';
        this.errorMessage = '';
        this.closeUserPermissions();
        this.cdr.detectChanges();
      },
      error: err => {
        this.isSavingUserPermissions = false;
        this.errorMessage = err.error?.error || 'Speichern der Benutzerberechtigungen fehlgeschlagen.';
        this.cdr.detectChanges();
      }
    });
  }

  private enforceReadDependency<T extends { name: string }>(
    list: T[],
    changedName: string,
    enabled: boolean,
    setter: (item: T, val: boolean) => void
  ): void {
    if (enabled) {
      const requiredRead = this.getRequiredReadPermission(changedName);
      if (requiredRead) {
        const readItem = list.find(i => i.name === requiredRead);
        if (readItem) setter(readItem, true);
      }
    } else if (changedName.endsWith('_READ')) {
      list.forEach(item => {
        if (item.name !== changedName && this.getRequiredReadPermission(item.name) === changedName) {
          setter(item, false);
        }
      });
    }
  }

  private getRequiredReadPermission(permissionName: string): string | null {
    if (!permissionName || permissionName.endsWith('_READ') || permissionName.endsWith('_VIEW')) return null;
    if (permissionName.startsWith('EMPLOYEE_ACCOUNT_')) return 'EMPLOYEE_READ';
    const idx = permissionName.lastIndexOf('_');
    if (idx <= 0) return null;
    const prefix = permissionName.substring(0, idx);
    return prefix === 'RETURN' ? 'ORDER_READ' : `${prefix}_READ`;
  }

  // === NAVIGATION, AUDIT-LOG & BENUTZERVERWALTUNG ===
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
    } else if (area === 'audit') {
      this.loadAuditLogs();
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

  loadAuditLogs(): void {
    this.adminService.getAuditLogs().subscribe({
      next: data => {
        this.auditLogs = data;
        this.filterAuditLogs();
        this.cdr.detectChanges();
      },
      error: err => {
        this.errorMessage = err.error?.error || 'Audit-Protokoll konnte nicht geladen werden.';
        this.cdr.detectChanges();
      }
    });
  }

  filterAuditLogs(): void {
    const term = this.auditSearchTerm.toLowerCase().trim();
    this.filteredAuditLogs = this.auditLogs.filter(entry => {
      const matchesModule = this.auditModuleFilter === 'ALL' || entry.module === this.auditModuleFilter;
      if (!matchesModule) return false;
      if (!term) return true;
      return (
        entry.actorLogin.toLowerCase().includes(term) ||
        entry.action.toLowerCase().includes(term) ||
        (entry.targetId ?? '').toLowerCase().includes(term) ||
        (entry.details ?? '').toLowerCase().includes(term)
      );
    });
  }

  get availableAuditModules(): string[] {
    return Array.from(new Set(this.auditLogs.map(l => l.module))).sort();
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
      },
      error: err => {
        this.errorMessage = err.error?.error || 'Sperren fehlgeschlagen.';
        this.cdr.detectChanges();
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
      },
      error: err => {
        this.errorMessage = err.error?.error || 'Entsperren fehlgeschlagen.';
        this.cdr.detectChanges();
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
        this.cdr.detectChanges();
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
