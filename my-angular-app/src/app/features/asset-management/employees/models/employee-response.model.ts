export interface EmployeeResponse {

  id: number;

  departmentId: number;

  departmentName: string;

  employeeNumber: string;

  firstName: string;

  lastName: string;

  email: string;

  phone: string;

  position: string;

  active: boolean;

  userId: number | null;

  login: string | null;

  role: string | null;

  accountCreated: boolean;

  passwordChangeRequired: boolean;

}