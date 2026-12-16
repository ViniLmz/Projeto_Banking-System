import { AccountType } from './account-type';

export interface RegistrationRequest {
  name: string;
  cpf: string;
  email: string;
  accountType: AccountType;
  username: string;
  password: string;
}