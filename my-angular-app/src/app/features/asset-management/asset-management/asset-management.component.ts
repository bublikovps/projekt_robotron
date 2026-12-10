import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

import { DepartmentsComponent } from '../departments/components/departments.component';
import { EmployeesComponent } from '../employees/components/employees.component';
import { ContractsComponent } from '../contracts/components/contracts.component';
import { DevicesComponent } from '../devices/components/devices.component';
import { SoftwareLicensesComponent } from '../software-licenses/components/software-licenses.component';
import { DeviceAssignmentsComponent } from '../device-assignments/components/device-assignments.component';
import { LicenseAssignmentsComponent } from '../license-assignments/components/license-assignments.component';
import { AssetValueComponent } from '../reports/asset-value/asset-value.component';
import { DepartmentAssetsComponent } from '../reports/department-assets/department-assets.component';
import { ActiveDevicesComponent } from '../reports/active-devices/active-devices.component';
import { ExpiringLicensesComponent } from '../reports/expiring-licenses/expiring-licenses.component';
import { BreadcrumbComponent, BreadcrumbItem } from '../../../shared/components/breadcrumb/breadcrumb.component';
import { AssetModelsComponent } from '../asset-models/components/asset-models.component';
import { AuthService } from '../../../core/services/auth.service';

type AssetArea = 'master-data' | 'operations' | 'analytics';
type AssetModule =
  | 'departments'
  | 'employees'
  | 'asset-models'
  | 'contracts'
  | 'devices'
  | 'software-licenses'
  | 'device-assignments'
  | 'license-assignments'
  | 'asset-value'
  | 'department-assets'
  | 'active-devices'
  | 'expiring-licenses';

@Component({
  selector: 'app-asset-management',
  standalone: true,
  imports: [
    CommonModule,
    BreadcrumbComponent,
    DepartmentsComponent,
    EmployeesComponent,
    AssetModelsComponent,
    ContractsComponent,
    DevicesComponent,
    SoftwareLicensesComponent,
    DeviceAssignmentsComponent,
    LicenseAssignmentsComponent,
    AssetValueComponent,
    DepartmentAssetsComponent,
    ActiveDevicesComponent,
    ExpiringLicensesComponent
  ],
  templateUrl: './asset-management.component.html',
  styleUrls: ['./asset-management.component.css']
})
export class AssetManagementComponent implements OnInit {
  selectedArea: AssetArea = 'master-data';
  selectedModule: AssetModule = 'departments';

  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    this.selectInitialAvailableAreaAndModule();
  }

  hasPermission(permission: string): boolean {
    return this.authService.hasPermission(permission);
  }

  hasAnyPermission(permissions: string[]): boolean {
    return this.authService.hasAnyPermission(permissions);
  }

  canViewMasterData(): boolean {
    return this.hasAnyPermission(['DEPARTMENT_READ', 'EMPLOYEE_READ', 'DEVICE_READ', 'CONTRACT_READ']);
  }

  canViewOperations(): boolean {
    return this.hasAnyPermission(['DEVICE_READ', 'LICENSE_READ', 'ASSIGNMENT_READ', 'LICENSE_ASSIGNMENT_READ']);
  }

  canViewAnalytics(): boolean {
    return this.hasPermission('REPORT_VIEW');
  }

  private selectInitialAvailableAreaAndModule(): void {
    if (this.canViewMasterData()) {
      this.selectArea('master-data');
    } else if (this.canViewOperations()) {
      this.selectArea('operations');
    } else if (this.canViewAnalytics()) {
      this.selectArea('analytics');
    }
  }

  selectArea(area: AssetArea): void {
    this.selectedArea = area;

    if (area === 'master-data') {
      if (this.hasPermission('DEPARTMENT_READ')) this.selectedModule = 'departments';
      else if (this.hasPermission('EMPLOYEE_READ')) this.selectedModule = 'employees';
      else if (this.hasPermission('DEVICE_READ')) this.selectedModule = 'asset-models';
      else if (this.hasPermission('CONTRACT_READ')) this.selectedModule = 'contracts';
      return;
    }

    if (area === 'operations') {
      if (this.hasPermission('DEVICE_READ')) this.selectedModule = 'devices';
      else if (this.hasPermission('LICENSE_READ')) this.selectedModule = 'software-licenses';
      else if (this.hasPermission('ASSIGNMENT_READ')) this.selectedModule = 'device-assignments';
      else if (this.hasPermission('LICENSE_ASSIGNMENT_READ')) this.selectedModule = 'license-assignments';
      return;
    }

    this.selectedModule = 'asset-value';
  }

  selectModule(module: AssetModule): void {
    this.selectedModule = module;
  }

  get breadcrumbItems(): BreadcrumbItem[] {
    const areaLabels: Record<AssetArea, string> = {
      'master-data': 'Master Data',
      operations: 'Operations',
      analytics: 'Analytics'
    };

    const moduleLabels: Record<AssetModule, string> = {
      departments: 'Departments',
      employees: 'Employees',
      'asset-models': 'Asset Models',
      contracts: 'Contracts',
      devices: 'Devices',
      'software-licenses': 'Software Licenses',
      'device-assignments': 'Device Assignments',
      'license-assignments': 'License Assignments',
      'asset-value': 'Asset Value',
      'department-assets': 'Department Assets',
      'active-devices': 'Active Devices',
      'expiring-licenses': 'Expiring Licenses'
    };

    return [
      { label: 'Arbeitsbereich', route: '/dashboard' },
      { label: 'Asset Management', route: '/asset-management' },
      { label: areaLabels[this.selectedArea] },
      { label: moduleLabels[this.selectedModule] }
    ];
  }
}
