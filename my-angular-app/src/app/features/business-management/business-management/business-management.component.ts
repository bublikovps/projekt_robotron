import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

import { CategoriesComponent } from '../categories/components/categories.component';
import { ProductsComponent } from '../products/components/products.component';
import { OrdersComponent } from '../orders/components/orders.component';
import { InventoryValueComponent } from '../reports/inventory-value/inventory-value.component';
import { LowStockComponent } from '../reports/low-stock/low-stock.component';
import { ProductMarginComponent } from '../reports/product-margin/product-margin.component';
import { SupplierInventoryComponent } from '../reports/supplier-inventory/supplier-inventory.component';
import { BreadcrumbComponent, BreadcrumbItem } from '../../../shared/components/breadcrumb/breadcrumb.component';
import { AuthService } from '../../../core/services/auth.service';

type BusinessArea = 'master-data' | 'sales' | 'analytics';
type BusinessModule =
  | 'categories'
  | 'products'
  | 'orders'
  | 'inventory-value'
  | 'low-stock'
  | 'product-margin'
  | 'supplier-inventory';

@Component({
  selector: 'app-business-management',
  standalone: true,
  imports: [
    CommonModule,
    BreadcrumbComponent,
    CategoriesComponent,
    ProductsComponent,
    OrdersComponent,
    InventoryValueComponent,
    LowStockComponent,
    ProductMarginComponent,
    SupplierInventoryComponent
  ],
  templateUrl: './business-management.component.html',
  styleUrls: ['./business-management.component.css']
})
export class BusinessManagementComponent implements OnInit {
  selectedArea: BusinessArea = 'master-data';
  selectedModule: BusinessModule = 'categories';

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
    return this.hasAnyPermission(['CATEGORY_READ', 'PRODUCT_READ']);
  }

  canViewSales(): boolean {
    return this.hasPermission('ORDER_READ');
  }

  canViewAnalytics(): boolean {
    return this.hasPermission('REPORT_VIEW');
  }

  private selectInitialAvailableAreaAndModule(): void {
    if (this.canViewMasterData()) {
      this.selectArea('master-data');
    } else if (this.canViewSales()) {
      this.selectArea('sales');
    } else if (this.canViewAnalytics()) {
      this.selectArea('analytics');
    }
  }

  selectArea(area: BusinessArea): void {
    this.selectedArea = area;

    if (area === 'master-data') {
      if (this.hasPermission('CATEGORY_READ')) this.selectedModule = 'categories';
      else if (this.hasPermission('PRODUCT_READ')) this.selectedModule = 'products';
      return;
    }

    if (area === 'sales') {
      this.selectedModule = 'orders';
      return;
    }

    this.selectedModule = 'inventory-value';
  }

  selectModule(module: BusinessModule): void {
    this.selectedModule = module;
  }

  get breadcrumbItems(): BreadcrumbItem[] {
    const areaLabels: Record<BusinessArea, string> = {
      'master-data': 'Master Data',
      sales: 'Sales',
      analytics: 'Analytics'
    };

    const moduleLabels: Record<BusinessModule, string> = {
      categories: 'Categories',
      products: 'Products',
      orders: 'Orders',
      'inventory-value': 'Inventory Value',
      'low-stock': 'Low Stock',
      'product-margin': 'Product Margin',
      'supplier-inventory': 'Supplier Inventory'
    };

    return [
      { label: 'Arbeitsbereich', route: '/dashboard' },
      { label: 'Business Management', route: '/business-management' },
      { label: areaLabels[this.selectedArea] },
      { label: moduleLabels[this.selectedModule] }
    ];
  }
}
