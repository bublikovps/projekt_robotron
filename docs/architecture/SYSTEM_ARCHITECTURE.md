\# Robotron Enterprise IT Resource \& Asset Management Platform



\## Vision



Robotron is a unified enterprise platform for:



\- Product Catalog Management

\- Warehouse Management

\- Asset Management

\- Identity & Access Management

\- Employee Lifecycle Management

\- Software License Management

\- Contract Management

\- Administration

\- Reporting and Analytics



The platform combines commercial inventory processes and internal company asset management within one system.



\---



\# Architecture Principle



Development always follows:



Business Domain

↓

Database

↓

Backend

↓

Frontend



The business domain is the source of truth.



Forbidden:



Frontend-driven architecture



Backend-driven database design



Database-first design without business requirements



\---



\# Technology Stack



\## Backend



\- Java 21

\- Spring Boot

\- Spring Security

\- JWT Authentication

\- Flyway

\- PostgreSQL

\- OpenAPI / Swagger



\## Frontend



\- Angular

\- TypeScript

\- Standalone Components

\- Angular Router



\## Infrastructure



\- Git

\- GitHub

\- GitHub Actions

\- Flyway Migration Management



\---



\# Domain Architecture



\## PUBLIC DOMAIN



Public website and catalog.



Modules:



\- Homepage

\- Catalog

\- About

\- News

\- Support



\---



\## SALES DOMAIN



Commercial product management.



Modules:



\- Product Catalog

\- Categories

\- Orders

\- Customer Management



Core Entities:



\- Product

\- Category

\- Order



\---



\## INVENTORY DOMAIN



Physical inventory management.



Modules:



\- Warehouse

\- Inventory Operations

\- Goods Receipt

\- Stock Management



Core Entities:



\- Product

\- Warehouse Stock



\---



\## ASSET DOMAIN



Internal company assets.



Modules:



\- Departments

\- Employees

\- Employment Contracts

\- Devices

\- Software Licenses

\- Asset Assignments



Core Entities:



\- Department

\- Employee

\- EmploymentContract

\- Device

\- SoftwareLicense

\- DeviceAssignment

\- LicenseAssignment



\---



\## FINANCIAL DOMAIN



Asset and inventory valuation.



Modules:



\- Asset Valuation

\- Inventory Valuation

\- Depreciation

\- Cost Centers

\- Financial Reports



Purpose:



Track the financial value of:



\- Products

\- Inventory

\- Devices

\- Company Assets



\---



\## ADMIN DOMAIN



Platform administration.



Modules:



\- Users

\- Roles

\- Permissions

\- System Settings


Responsibilities:

- User Accounts
- Authentication
- Authorization
- Roles
- Permissions
- Password Policies
- Account Locking
- Account Recovery
- First Login Password Change

Purpose:

Identity and Access Management (IAM)

The Admin Domain is not responsible for employee contracts,
departments or asset assignments.



\---

## HR DOMAIN

Employee lifecycle management.

Modules:

- Employees
- Employment Contracts
- Organizational Structure

Core Entities:

- Employee
- Department
- EmploymentContract

Responsibilities:

- Hiring
- Employee Master Data
- Department Assignment
- Contract Management
- Termination Process

Purpose:

Maintain employee information.

Employee records are linked to user accounts
through Identity Management.



\## GOVERNANCE DOMAIN



Compliance and reporting.



Modules:



\- Audit Logging

\- Reporting

\- Analytics



\---



\# Security Model



Roles:

ROLE_CUSTOMER

External B2B customer.

No employee record required.

---

ROLE_MANAGER

Internal employee.

Can manage operational processes.

Requires employee record.

---

ROLE_ADMIN

Identity and platform administrator.

Manages:

- User Accounts
- Passwords
- Roles
- Permissions

Requires employee record.

---

ROLE_DIRECTOR

Executive role.

Full business reporting access.

Requires employee record.



Authorization hierarchy:



Permission

↓

Role

↓

Backend Security

↓

Frontend Visibility



\---



\# Master Data Standard



Each master data entity must support:



Create



Read



Update



Archive



Restore



Permanent Delete



Entities:



\- Category

\- Product

\- Department

\- Employee

\- EmploymentContract

\- Device

\- SoftwareLicense



\---



\# Business Process Entities



Business entities expose actions instead of generic updates.



DeviceAssignment



\- Return

\- Lost

\- Damaged



LicenseAssignment



\- Revoke

\- Transfer

\- Expire



\---



# Identity & Employee Architecture

The platform distinguishes between identities and employees.

User
represents a technical account.

Employee
represents a company worker.

Relationship:

Employee
↓
User
↓
Roles
↓
Permissions

Rules:

Employee 1 → 0..1 User

A User may exist without an Employee.

Examples:

Customer
→ User only

Manager
→ Employee + User

Administrator
→ Employee + User

Director
→ Employee + User

The employee record is the master entity for all internal workers.

The user account represents authentication and authorization only.




\---



\# Audit Standard



Every core entity contains:



\- created\_at

\- updated\_at

\- active



Purpose:



\- Reporting

\- Auditing

\- Compliance

\- History Tracking



\---



\# Reporting Targets



Inventory Value



Asset Value



Department Asset Value



Device Lifecycle Reports



License Utilization



Employee Asset Reports



Disposed Asset Reports



Financial Analysis

