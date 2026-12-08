export interface CurrentUserResponse {

  id: number;

  login: string;

  role: string;

  permissions: string[];

  passwordChangeRequired: boolean;
}