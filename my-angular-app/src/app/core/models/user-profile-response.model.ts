import { EmployeeDetailsResponse } from '../../features/asset-management/employees/models/employee-details-response.model';

export interface UserProfileResponse {
  id: number;
  login: string;
  email: string;
  customerType: 'PRIVATE' | 'BUSINESS' | null;
  vorname: string | null;
  nachname: string | null;
  accountBalance: number | null;
  companyName: string | null;
  ustIdnr: string | null;
  defaultShippingAddress: string | null;
  createdAt: string;
  passwordChangeRequired: boolean;
  employeeDetails?: EmployeeDetailsResponse | null;
}
