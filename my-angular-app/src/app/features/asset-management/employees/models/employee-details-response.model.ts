export interface EmployeeAccountInfo {

  userId: number;

  login: string;

  role: string;

  active: boolean;

  passwordChangeRequired: boolean;

}

export interface EmployeeContractInfo {

  contractNumber: string;

  contractType: string;

  weeklyHours: number;

  salary: number;

  startDate: string;

  endDate: string | null;

}

export interface EmployeeDeviceInfo {

  id: number;

  inventoryNumber: string;

  productName: string;

  status: string;

  assignedDate: string | null;

}

export interface EmployeeLicenseInfo {

  id: number;

  licenseNumber: string;

  softwareName: string;

  vendor: string;

  assignedDate: string | null;

}

export interface EmployeeDetailsResponse {

  id: number;

  employeeNumber: string;

  firstName: string;

  lastName: string;

  email: string;

  phone: string | null;

  department: string;

  position: string;

  hireDate: string;

  active: boolean;

  account: EmployeeAccountInfo | null;

  contract: EmployeeContractInfo | null;

  devices: EmployeeDeviceInfo[];

  licenses: EmployeeLicenseInfo[];

}